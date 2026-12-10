package com.insnb.digitalization_service.document.controller;

import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.document.service.IMedicalDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/medical-documents")
@RequiredArgsConstructor
public class MedicalDocumentController {

    private final IMedicalDocumentService<MedicalDocument> medicalDocumentService;

    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(@PathVariable UUID documentId) {
        medicalDocumentService.deleteCompletely(documentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/{documentId}/file", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<Resource> getProcessedFile(@PathVariable UUID documentId) {
        return medicalDocumentService.findById(documentId)
                .map(doc -> {
                    String pathStr = (doc.getProcessPath() != null && !doc.getProcessPath().isBlank())
                            ? doc.getProcessPath()
                            : doc.getSourcePath();
                    if (pathStr == null || pathStr.isBlank()) {
                        return ResponseEntity.notFound().<Resource>build();
                    }
                    Path path = Path.of(pathStr);
                    if (!Files.exists(path) || !Files.isRegularFile(path)) {
                        return ResponseEntity.notFound().<Resource>build();
                    }
                    ContentDisposition disposition = ContentDisposition.inline()
                            .filename(doc.getOriginalName() != null ? doc.getOriginalName() : "documento.pdf", StandardCharsets.UTF_8)
                            .build();
                    return ResponseEntity.ok()
                            .contentType(MediaType.APPLICATION_PDF)
                            .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                            .<Resource>body(new FileSystemResource(path));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
