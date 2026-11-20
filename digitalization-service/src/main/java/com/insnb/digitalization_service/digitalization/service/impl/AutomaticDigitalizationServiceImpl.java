package com.insnb.digitalization_service.digitalization.service.impl;



import com.insnb.digitalization_service.configuration.entity.ConfigDigitalization;
import com.insnb.digitalization_service.configuration.service.IConfigDigitalizationService;
import com.insnb.digitalization_service.digitalization.service.IAutomaticDigitalizationService;
import com.insnb.digitalization_service.digitalization.storage.service.IDocumentRegistrationService;
import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.processing.entity.BatchProcess;
import com.insnb.digitalization_service.processing.entity.JobProcess;
import com.insnb.digitalization_service.processing.service.IBatchProcessService;
import com.insnb.digitalization_service.processing.service.IJobProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AutomaticDigitalizationServiceImpl implements IAutomaticDigitalizationService {

    private static final String CONFIGURATION_NAME =
            "DIGITALIZATION_DEFAULT";

    private final IDocumentRegistrationService documentRegistrationService;

    private final IConfigDigitalizationService<ConfigDigitalization>
            configDigitalizationService;

    private final IJobProcessService<JobProcess> jobProcessService;

    private final IBatchProcessService<BatchProcess> batchProcessService;

    private final ObjectMapper objectMapper;

    @Override
    public UUID createAutomaticDigitalizationJob(Path filePath)
            throws IOException {

        // 1. Recuperar configuración activa
        ConfigDigitalization activeConfiguration =
                configDigitalizationService
                        .findActiveByName(CONFIGURATION_NAME)
                        .orElseThrow(() -> new IllegalStateException(
                                "No active digitalization configuration found: "
                                        + CONFIGURATION_NAME
                        ));

        // 2. Obtener parámetros del JSONB
        JsonNode configuration =
                activeConfiguration.getConfiguration();

        Integer pagesToProcess =
                getRequiredInteger(configuration, "pagesToProcess");

        Integer pagesByBatch =
                getRequiredInteger(configuration, "pagesByBatch");

        Integer priorityValue =
                getRequiredInteger(configuration, "priority");

        JsonNode confidenceNode =
                configuration.get("rangeConfidence");

        if (confidenceNode == null || !confidenceNode.isNumber()) {
            throw new IllegalArgumentException(
                    "Invalid rangeConfidence configuration"
            );
        }

        BigDecimal rangeConfidence =
                confidenceNode.decimalValue();

        if (rangeConfidence.compareTo(BigDecimal.ZERO) < 0
                || rangeConfidence.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException(
                    "rangeConfidence must be between 0 and 1"
            );
        }

        if (pagesToProcess <= 0) {
            throw new IllegalArgumentException(
                    "pagesToProcess must be greater than zero"
            );
        }

        if (pagesByBatch <= 0) {
            throw new IllegalArgumentException(
                    "pagesByBatch must be greater than zero"
            );
        }

        if (priorityValue < 0 || priorityValue > Short.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "Invalid priority value"
            );
        }

        Short priority = priorityValue.shortValue();

        // 3. Registrar documento
        MedicalDocument document =
                documentRegistrationService.registerDocument(filePath);

        // 4. Obtener todas las páginas del documento
        Integer totalDocumentPages = document.getQuantityPage();

        if (totalDocumentPages == null || totalDocumentPages <= 0) {
            throw new IllegalStateException(
                    "The document does not have a valid page count"
            );
        }

        if (pagesToProcess > totalDocumentPages) {
            throw new IllegalArgumentException(
                    "Configured pagesToProcess cannot exceed the total PDF pages"
            );
        }

        // 5. Construir trabajo automático
        JobProcess job = new JobProcess();

        job.setMedicalDocument(document);
        job.setSource("AUTOMATIC");
        job.setStatus("PENDING");
        job.setPagesToProcess(pagesToProcess);
        job.setPagesByBatch(pagesByBatch);
        job.setRangeConfidence(rangeConfidence);

        // 6. Guardar snapshot de configuración
        JsonNode snapshotConfiguration = objectMapper.valueToTree(
                Map.of(
                        "priority", priority,
                        "pagesByBatch", pagesByBatch,
                        "pagesToProcess", pagesToProcess,
                        "rangeConfidence", rangeConfidence
                )
        );

        job.setSnapshotConfiguration(snapshotConfiguration);
        job.setPriority(priority);
        job.setRequestDate(Instant.now());
        job.setRequestUser(null);

        // 7. Guardar trabajo
        JobProcess savedJob = jobProcessService.save(job);

        // 8. Generar lotes
        batchProcessService.createBatches(savedJob);

        return savedJob.getId();
    }

    private Integer getRequiredInteger(
            JsonNode configuration,
            String property
    ) {
        JsonNode value = configuration.get(property);

        if (value == null || !value.isIntegralNumber()
                || !value.canConvertToInt()) {
            throw new IllegalArgumentException(
                    "Invalid configuration property: " + property
            );
        }

        return value.intValue();
    }
}
