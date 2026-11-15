package com.insnb.digitalization_service.digitalization.storage.service.impl;

import com.insnb.digitalization_service.digitalization.config.StorageProperties;
import com.insnb.digitalization_service.digitalization.storage.service.ISourceFileProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;


@Service
@RequiredArgsConstructor
public class LocalFileProvider implements ISourceFileProvider {

    private final StorageProperties storageProperties;

    @Override
    public List<Path> findAvailableFiles() throws IOException {

        Path incomingDirectory = Path.of(
                storageProperties.getIncoming().getLocation()
        ).toAbsolutePath().normalize();

        if (!Files.exists(incomingDirectory)
                || !Files.isDirectory(incomingDirectory)) {
            return List.of();
        }

        try (Stream<Path> files = Files.list(incomingDirectory)) {
            return files
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName()
                            .toString()
                            .toLowerCase(Locale.ROOT)
                            .endsWith(".pdf"))
                    .filter(this::isFileReady)
                    .toList();
        }
    }

    private boolean isFileReady(Path file) {

        try {
            long initialSize = Files.size(file);

            Thread.sleep(storageProperties.getIncoming().getStabilityCheckInterval());

            long finalSize = Files.size(file);

            return initialSize > 0 && initialSize == finalSize;

        } catch (IOException | InterruptedException exception) {

            if (exception instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            return false;
        }
    }
}
