package com.insnb.digitalization_service.digitalization.service.impl;

import com.insnb.digitalization_service.digitalization.service.IDigitalizationService;
import com.insnb.digitalization_service.digitalization.storage.service.IDocumentRegistrationService;
import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.processing.entity.JobProcess;
import com.insnb.digitalization_service.processing.entity.BatchProcess;
import com.insnb.digitalization_service.processing.service.IJobProcessService;
import com.insnb.digitalization_service.processing.service.IBatchProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.JsonNode;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DigitalizationServiceImpl implements IDigitalizationService {

    private final IDocumentRegistrationService documentRegistrationService;
    private final IJobProcessService<JobProcess> jobProcessService;
    private final IBatchProcessService<BatchProcess> batchProcessService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public UUID createDigitalizationJob(
            MultipartFile file,
            Integer pagesToProcess,
            Integer pagesByBatch,
            BigDecimal rangeConfidence,
            Short priority,
            UUID requestUser
    ) throws IOException {

        // 1. Validar los parámetros generales.
        validateRequest(
                pagesToProcess,
                pagesByBatch,
                rangeConfidence
        );

        // 2. Registrar el documento y validar sus páginas reales.
        MedicalDocument document =
                documentRegistrationService.registerDocument(
                        file,
                        pagesToProcess
                );

        // 3. Crear el trabajo de digitalización.
        JobProcess job = new JobProcess();

        job.setMedicalDocument(document);
        job.setSource("MANUAL");
        job.setStatus("PENDING");
        job.setPagesToProcess(pagesToProcess);
        job.setPagesByBatch(pagesByBatch);
        job.setRangeConfidence(rangeConfidence);
        JsonNode snapshotConfiguration = objectMapper.valueToTree(
                java.util.Map.of(
                        "pagesToProcess", pagesToProcess,
                        "pagesByBatch", pagesByBatch,
                        "rangeConfidence", rangeConfidence,
                        "priority", priority != null ? priority : (short) 5
                )
        );

        job.setSnapshotConfiguration(snapshotConfiguration);
        job.setPriority(priority != null ? priority : (short) 5);
        job.setRequestDate(Instant.now());
        job.setRequestUser(requestUser);

        // 4. Guardar el trabajo.
        JobProcess savedJob = jobProcessService.save(job);

        // 5. Generar los lotes y publicar el evento correspondiente.
        batchProcessService.createBatches(savedJob);

        // 6. Devolver el identificador del trabajo.
        return savedJob.getId();
    }

    private void validateRequest(
            Integer pagesToProcess,
            Integer pagesByBatch,
            BigDecimal rangeConfidence
    ) {

        if (pagesToProcess == null || pagesToProcess <= 0) {
            throw new IllegalArgumentException(
                    "Pages to process must be greater than zero"
            );
        }

        if (pagesByBatch == null || pagesByBatch <= 0) {
            throw new IllegalArgumentException(
                    "Pages by batch must be greater than zero"
            );
        }

        if (rangeConfidence == null
                || rangeConfidence.compareTo(BigDecimal.ZERO) < 0
                || rangeConfidence.compareTo(BigDecimal.ONE) > 0) {

            throw new IllegalArgumentException(
                    "Confidence range must be between 0 and 1"
            );
        }
    }
}