package com.insnb.digitalization_service.digitalization.controller;

import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.document.service.IMedicalDocumentService;
import com.insnb.digitalization_service.digitalization.storage.service.IFileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/medical-documents")
@RequiredArgsConstructor
public class MedicalDocumentController {

    private final IMedicalDocumentService<MedicalDocument> medicalDocumentService;
    private final IFileStorageService fileStorageService;

    @GetMapping("/{documentId}/file")
    public ResponseEntity<Resource> downloadProcessedPdf(
            @PathVariable UUID documentId) throws IOException {

        MedicalDocument document = medicalDocumentService
                .findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Medical document not found: " + documentId
                ));

        Path pdfPath = fileStorageService.getProcessedFile(
                document.getProcessPath()
        );

        Resource resource = new FileSystemResource(pdfPath);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + pdfPath.getFileName() + "\""
                )
                .contentLength(pdfPath.toFile().length())
                .body(resource);
    }
}
