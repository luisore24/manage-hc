package com.insnb.digitalization_service.digitalization.storage.service.impl;

import com.insnb.digitalization_service.digitalization.config.StorageProperties;
import com.insnb.digitalization_service.digitalization.storage.service.IFileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements IFileStorageService {



    private final StorageProperties storageProperties;

    @Override
    public Path storeOriginalFile(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        String contentType = file.getContentType();

        if (!"application/pdf".equalsIgnoreCase(contentType)) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        Path storageDirectory = Path.of(
                storageProperties.getSourceDirectory()
        ).toAbsolutePath().normalize();

        Files.createDirectories(storageDirectory);

        String storageName = UUID.randomUUID() + ".pdf";

        Path destination = storageDirectory.resolve(storageName).normalize();

        if (!destination.getParent().equals(storageDirectory)) {
            throw new IllegalArgumentException("Invalid storage destination");
        }

        try (var inputStream = file.getInputStream()) {
            Files.copy(
                    inputStream,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }

        return destination;
    }

    @Override
    public Path copyToProcessed(Path sourceFile, UUID documentId) throws IOException {

        if (sourceFile == null) {
            throw new IllegalArgumentException("Source file cannot be null");
        }

        if (documentId == null) {
            throw new IllegalArgumentException("Document ID cannot be null");
        }

        Path source = sourceFile.toAbsolutePath().normalize();

        if (!Files.exists(source) || !Files.isRegularFile(source)) {
            throw new IllegalArgumentException("Source file does not exist");
        }

        Path processedDirectory = Path.of(
                storageProperties.getProcessedDirectory()
        ).toAbsolutePath().normalize();

        Files.createDirectories(processedDirectory);

        String fileName = "HC_" + documentId + ".pdf";

        Path destination = processedDirectory
                .resolve(fileName)
                .normalize();

        if (!destination.getParent().equals(processedDirectory)) {
            throw new IllegalArgumentException("Invalid processed destination");
        }

        Files.copy(
                source,
                destination,
                StandardCopyOption.REPLACE_EXISTING
        );

        if (Files.size(source) != Files.size(destination)) {
            Files.deleteIfExists(destination);
            throw new IOException("File copy verification failed");
        }

        return destination;
    }

    @Override
    public Path getProcessedFile(String processPath) throws IOException {

        if (processPath == null || processPath.isBlank()) {
            throw new IllegalArgumentException("Processed file path cannot be empty");
        }

        Path processedDirectory = Path.of(
                storageProperties.getProcessedDirectory()
        ).toAbsolutePath().normalize();

        Path filePath = Path.of(processPath)
                .toAbsolutePath()
                .normalize();

        if (!filePath.startsWith(processedDirectory)) {
            throw new SecurityException("File is outside the processed directory");
        }

        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            throw new IOException("Processed file does not exist");
        }

        if (!filePath.getFileName().toString().toLowerCase().endsWith(".pdf")) {
            throw new IOException("File is not a PDF");
        }

        return filePath;
    }


}
