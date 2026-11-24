package com.insnb.digitalization_service.digitalization.storage.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;

public interface IFileStorageService {

    Path storeOriginalFile(MultipartFile file) throws IOException;

    Path copyToProcessed(Path sourceFile, UUID documentId) throws IOException;

    Path getProcessedFile(String processPath) throws IOException;

}
