package com.insnb.digitalization_service.ai.event;

import com.insnb.digitalization_service.ai.entity.AIProcess;
import com.insnb.digitalization_service.ai.repository.AIProcessRepository;
import com.insnb.digitalization_service.digitalization.storage.service.IFileStorageService;
import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.document.service.IMedicalDocumentService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Path;


@Component
@RequiredArgsConstructor
@Slf4j
public class AIProcessCompletedListener {

    private final AIProcessRepository aiProcessRepository;
    private final IFileStorageService fileStorageService;
    private final IMedicalDocumentService<MedicalDocument> medicalDocumentService;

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

        try {
            Path processedPath = fileStorageService.copyToProcessed(sourcePath, document.getId());

            document.setProcessPath(processedPath.toString());

            medicalDocumentService.save(document);

            log.info(
                    "Medical document copied successfully. DocumentId: {}",
                    document.getId()
            );

        } catch (IOException e) {
            log.error(
                    "Failed to copy medical document. DocumentId: {}",
                    document.getId(),
                    e
            );
        }
    }
}