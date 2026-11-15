package com.insnb.digitalization_service.digitalization.storage.service;

import com.insnb.digitalization_service.document.entity.MedicalDocument;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

public interface IDocumentRegistrationService {

    MedicalDocument registerDocument(
            MultipartFile file,
            Integer pagesToProcess
    ) throws IOException;

    MedicalDocument registerDocument(
            Path filePath
    ) throws IOException;

}