package com.insnb.digitalization_service.ai.event;

import com.insnb.digitalization_service.ai.entity.AIProcess;
import com.insnb.digitalization_service.ai.entity.FieldExtracted;
import com.insnb.digitalization_service.ai.repository.AIProcessRepository;
import com.insnb.digitalization_service.ai.repository.FieldExtractedRepository;
import com.insnb.digitalization_service.digitalization.config.StorageProperties;
import com.insnb.digitalization_service.digitalization.storage.service.IFileStorageService;
import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.document.service.IMedicalDocumentService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClient;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class AIProcessCompletedListener {

    private final AIProcessRepository aiProcessRepository;
    private final FieldExtractedRepository fieldExtractedRepository;
    private final IFileStorageService fileStorageService;
    private final StorageProperties storageProperties;
    private final IMedicalDocumentService<MedicalDocument> medicalDocumentService;
    private final PlatformTransactionManager transactionManager;

    @Value("${app.stage2.base-url:http://localhost:8080}")
    private String stage2BaseUrl;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAIProcessCompleted(AIProcessCompletedEvent event) {
        log.info(
                "AI process completed event received. ProcessId: {}",
                event.processId()
        );

        AIProcess process = aiProcessRepository
                .findWithJobAndDocumentById(event.processId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "AI process not found: " + event.processId()
                ));

        finalizarYNotificarEtapa2(process);
    }

    /**
     * Al iniciar el servicio, recupera cualquier documento cuyo OCR + IA ya finalizaron
     * pero quedó sin processPath guardado por el bug previo de AFTER_COMMIT.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void recuperarDocumentosPendientesDeCierre() {
        List<AIProcess> completados;
        try {
            completados = aiProcessRepository.findByStatus("COMPLETED");
        } catch (Exception e) {
            log.warn("No se pudo consultar procesos IA completados al inicio: {}", e.getMessage());
            return;
        }

        for (AIProcess process : completados) {
            try {
                if (process.getJob() == null || process.getJob().getMedicalDocument() == null) {
                    continue;
                }
                MedicalDocument doc = process.getJob().getMedicalDocument();
                if (doc.getProcessPath() == null || doc.getProcessPath().isBlank()) {
                    log.info(
                            "Recuperando documento con OCR/IA completos sin processPath: {} ({})",
                            doc.getOriginalName(),
                            doc.getId()
                    );
                    finalizarYNotificarEtapa2(process);
                }
            } catch (Exception e) {
                log.warn(
                        "No se pudo recuperar proceso IA {}: {}",
                        process.getId(),
                        e.getMessage()
                );
            }
        }
    }

    private void finalizarYNotificarEtapa2(AIProcess process) {
        MedicalDocument document = process.getJob().getMedicalDocument();
        Path sourcePath = document.getSourcePath() != null ? Path.of(document.getSourcePath()) : null;

        Path processedPath;
        try {
            if (sourcePath != null && Files.exists(sourcePath) && Files.isRegularFile(sourcePath)) {
                processedPath = fileStorageService.copyToProcessed(sourcePath, document.getId());
            } else {
                Path existente = Path.of(storageProperties.getProcessedDirectory())
                        .toAbsolutePath()
                        .normalize()
                        .resolve("HC_" + document.getId() + ".pdf");
                if (!Files.exists(existente) || !Files.isRegularFile(existente)) {
                    log.warn(
                            "No existe archivo fuente ni procesado en disco para documento {} ({})",
                            document.getOriginalName(),
                            document.getId()
                    );
                    return;
                }
                processedPath = existente;
            }

            TransactionTemplate requiresNewTx = new TransactionTemplate(transactionManager);
            requiresNewTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            final Path finalProcessedPath = processedPath;

            requiresNewTx.executeWithoutResult(status -> {
                MedicalDocument managed = medicalDocumentService.findById(document.getId())
                        .orElse(document);
                managed.setProcessPath(finalProcessedPath.toString());
                medicalDocumentService.save(managed);
            });

            log.info(
                    "Medical document copied and processPath persisted successfully. DocumentId: {}",
                    document.getId()
            );
        } catch (Exception e) {
            log.error(
                    "Failed to copy or persist processPath for medical document. DocumentId: {}: {}",
                    document.getId(),
                    e.getMessage()
            );
            return;
        }

        notificarEtapa2(process, document, processedPath);
    }

    private void notificarEtapa2(AIProcess process, MedicalDocument document, Path processedPath) {
        try {
            List<FieldExtracted> campos = fieldExtractedRepository
                    .findByJob_IdOrderByPageNumberAsc(process.getJob().getId());

            List<Map<String, Object>> extractedFields = new ArrayList<>();
            boolean tieneTipoDoc = false;
            Double confNumDoc = null;

            for (FieldExtracted f : campos) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("fieldName", f.getFieldName());
                String val = (f.getNormalizedValue() != null && !f.getNormalizedValue().isBlank())
                        ? f.getNormalizedValue()
                        : f.getOriginalValue();
                double conf = f.getConfidence() != null ? f.getConfidence().doubleValue() : 0.0;
                item.put("value", val);
                item.put("confidence", conf);
                item.put("pageNumber", f.getPageNumber() != null ? f.getPageNumber() : 1);
                extractedFields.add(item);

                if ("tipoDocumento".equalsIgnoreCase(f.getFieldName())) {
                    tieneTipoDoc = true;
                } else if ("numeroDocumento".equalsIgnoreCase(f.getFieldName()) && val != null && !val.isBlank()) {
                    confNumDoc = conf;
                }
            }

            if (!tieneTipoDoc && confNumDoc != null) {
                Map<String, Object> tipoItem = new LinkedHashMap<>();
                tipoItem.put("fieldName", "tipoDocumento");
                tipoItem.put("value", "DNI");
                tipoItem.put("confidence", confNumDoc);
                tipoItem.put("pageNumber", 1);
                extractedFields.add(tipoItem);
            }

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("documentId", document.getId());
            payload.put("jobId", process.getJob().getId());
            payload.put("originalFileName", document.getOriginalName());
            payload.put("processedFileName", processedPath.getFileName().toString());
            payload.put("hashSha256", document.getHashSha256() != null ? document.getHashSha256().trim() : null);
            payload.put("extractedFields", extractedFields);

            RestClient.create(stage2BaseUrl)
                    .post()
                    .uri("/api/v1/integracion/documentos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            log.info(
                    "Documento integrado exitosamente en Etapa 2 ({}). DocumentId: {}",
                    stage2BaseUrl,
                    document.getId()
            );
        } catch (Exception ex) {
            log.warn(
                    "No se pudo notificar a Etapa 2 para el documento {}: {}",
                    document.getId(),
                    ex.getMessage()
            );
        }
    }
}
