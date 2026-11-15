package com.insnb.digitalization_service.ocr.dto.util;

import lombok.Getter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@Getter
public class BatchGenerateImage implements AutoCloseable{


    private final Path directory;

    private final Map<String, Path> imagesByPartName;

    public BatchGenerateImage(
            Path directory,
            Map<String, Path> imagesByPartName) {

        this.directory = directory;
        this.imagesByPartName = Map.copyOf(imagesByPartName);
    }

    @Override
    public void close() throws IOException {

        IOException cleanupException = null;

        try (var files = Files.list(directory)) {

            for (Path file : files.toList()) {

                try {
                    Files.deleteIfExists(file);
                } catch (IOException ex) {

                    if (cleanupException == null) {
                        cleanupException = ex;
                    } else {
                        cleanupException.addSuppressed(ex);
                    }
                }
            }
        }

        try {
            Files.deleteIfExists(directory);
        } catch (IOException ex) {

            if (cleanupException == null) {
                cleanupException = ex;
            } else {
                cleanupException.addSuppressed(ex);
            }
        }

        if (cleanupException != null) {
            throw cleanupException;
        }
    }


}
