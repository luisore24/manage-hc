package com.insnb.digitalization_service.digitalization.storage.service.impl;

import com.insnb.digitalization_service.digitalization.service.IAutomaticDigitalizationService;
import com.insnb.digitalization_service.digitalization.storage.service.IFileHashService;
import com.insnb.digitalization_service.digitalization.storage.service.ISourceFileProvider;
import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.document.service.IMedicalDocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SourceFileMonitor {

    private final ISourceFileProvider sourceFileProvider;

    private final IAutomaticDigitalizationService
            automaticDigitalizationService;

    private final IFileHashService fileHashService;

    private final IMedicalDocumentService<MedicalDocument>
            medicalDocumentService;

    @Scheduled(
            fixedDelayString = "${app.storage.incoming.scan-interval:10000}"
    )
    public void scanIncomingDirectory() {

        log.info("Starting incoming directory scan...");

        try {
            List<Path> availableFiles =
                    sourceFileProvider.findAvailableFiles();

            log.info(
                    "Incoming directory scan completed. Files found: {}",
                    availableFiles.size()
            );

            for (Path file : availableFiles) {

                try {
                    // 1. Calcular hash del archivo
                    String hashSha256 =
                            fileHashService.calculateSha256(file);

                    // 2. Verificar si ya está registrado
                    boolean alreadyRegistered =
                            !medicalDocumentService
                                    .findByHashSha256(hashSha256)
                                    .isEmpty();

                    if (alreadyRegistered) {
                        log.info(
                                "File already registered. Skipping ingestion: {}",
                                file.getFileName()
                        );
                        continue;
                    }

                    // 3. Iniciar digitalización automática
                    UUID jobId =
                            automaticDigitalizationService
                                    .createAutomaticDigitalizationJob(file);

                    log.info(
                            "Automatic digitalization job created. File: {}, Job ID: {}",
                            file.getFileName(),
                            jobId
                    );

                } catch (IOException | RuntimeException exception) {

                    log.error(
                            "Failed to ingest file: {}",
                            file.toAbsolutePath(),
                            exception
                    );
                }
            }

        } catch (IOException exception) {

            log.error(
                    "Error scanning incoming directory",
                    exception
            );
        }
    }
}