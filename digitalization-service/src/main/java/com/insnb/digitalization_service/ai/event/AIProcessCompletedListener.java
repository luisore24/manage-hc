package com.insnb.digitalization_service.ai.event;

import com.insnb.digitalization_service.ai.entity.AIProcess;
import com.insnb.digitalization_service.ai.repository.AIProcessRepository;
import com.insnb.digitalization_service.integration.service.DocumentIntegrationService;
import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.document.service.IMedicalDocumentService;
import com.insnb.digitalization_service.digitalization.storage.service.IFileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import jakarta.persistence.EntityNotFoundException;
import java.io.IOException;
import java.nio.file.Path;

@Component
@RequiredArgsConstructor
@Slf4j
public class AIProcessCompletedListener {

    private final AIProcessRepository aiProcessRepository;
    private final IFileStorageService fileStorageService;
    private final IMedicalDocumentService<MedicalDocument> medicalDocumentService;
    private final DocumentIntegrationService documentIntegrationService;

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

        MedicalDocument document = process.getJob().getMedicalDocument();

        Path sourcePath = Path.of(document.getSourcePath());

        // 1. Copy the original PDF to the processed repository.
        try {

            Path processedPath = fileStorageService.copyToProcessed(
                    sourcePath,
                    document.getId()
            );

            // 2. Update the processed document path.
            medicalDocumentService.updateProcessPath(
                    document.getId(),
                    processedPath.toString()
            );

            log.info(
                    "Processed path after update. DocumentId: {}, Path: {}",
                    document.getId(),
                    processedPath
            );

            log.info(
                    "Medical document copied successfully. DocumentId: {}",
                    document.getId()
            );

        } catch (IOException e) {

            log.error(
                    "Failed to copy medical document. DocumentId: {}. "
                            + "Integration with Stage 2 will not be executed.",
                    document.getId(),
                    e
            );

            return;
        }

        // 3. Integrate the extracted information with Stage 2.
        try {

            documentIntegrationService.integrateDocument(
                    process.getJob().getId()
            );

            log.info(
                    "Medical document integration completed. DocumentId: {}",
                    document.getId()
            );

        } catch (Exception e) {

            log.error(
                    "Medical document integration failed. DocumentId: {}. "
                            + "AI process remains COMPLETED.",
                    document.getId(),
                    e
            );
        }
    }
}