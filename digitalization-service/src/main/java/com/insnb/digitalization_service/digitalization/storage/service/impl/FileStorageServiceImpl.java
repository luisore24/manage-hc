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
}
