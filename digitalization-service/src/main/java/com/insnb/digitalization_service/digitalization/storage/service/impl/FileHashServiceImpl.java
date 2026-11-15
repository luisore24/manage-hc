package com.insnb.digitalization_service.digitalization.storage.service.impl;

import com.insnb.digitalization_service.digitalization.storage.service.IFileHashService;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class FileHashServiceImpl  implements IFileHashService {

    @Override
    public String calculateSha256(Path filePath) throws IOException {

        if (filePath == null || !Files.isRegularFile(filePath)) {
            throw new IllegalArgumentException("File does not exist");
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            try (InputStream inputStream = Files.newInputStream(filePath)) {

                byte[] buffer = new byte[8192];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    digest.update(buffer, 0, bytesRead);
                }
            }

            return HexFormat.of().formatHex(digest.digest());

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    exception
            );
        }
    }
}
