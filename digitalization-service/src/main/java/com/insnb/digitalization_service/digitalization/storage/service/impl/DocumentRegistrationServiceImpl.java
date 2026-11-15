package com.insnb.digitalization_service.digitalization.storage.service.impl;

import com.insnb.digitalization_service.digitalization.storage.service.IDocumentRegistrationService;
import com.insnb.digitalization_service.digitalization.storage.service.IFileHashService;
import com.insnb.digitalization_service.digitalization.storage.service.IFileStorageService;
import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.document.service.IMedicalDocumentService;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class DocumentRegistrationServiceImpl
        implements IDocumentRegistrationService {

    private final IFileStorageService fileStorageService;
    private final IFileHashService fileHashService;
    private final IMedicalDocumentService<MedicalDocument> medicalDocumentService;

    @Override
    @Transactional
    public MedicalDocument registerDocument(
            MultipartFile file,
            Integer pagesToProcess
    ) throws IOException {

        Path storedPath = fileStorageService.storeOriginalFile(file);

        try {

            // 1. Calcular el hash SHA-256.
            String hashSha256 =
                    fileHashService.calculateSha256(storedPath);

            // 2. Verificar si el documento ya existe.
            List<MedicalDocument> existingDocuments =
                    medicalDocumentService.findByHashSha256(hashSha256);

            if (!existingDocuments.isEmpty()) {
                throw new IllegalStateException(
                        "Document already registered with the same SHA-256 hash"
                );
            }

            // 3. Obtener la cantidad real de páginas del PDF.
            Integer quantityPage;

            try (PDDocument pdfDocument =
                         Loader.loadPDF(storedPath.toFile())) {

                quantityPage = pdfDocument.getNumberOfPages();
            }

            // 4. Validar la cantidad de páginas solicitadas.
            if (pagesToProcess == null || pagesToProcess <= 0) {
                throw new IllegalArgumentException(
                        "Pages to process must be greater than zero"
                );
            }

            if (quantityPage <= 0) {
                throw new IllegalArgumentException(
                        "PDF document does not contain pages"
                );
            }

            if (pagesToProcess > quantityPage) {
                throw new IllegalArgumentException(
                        "Pages to process cannot exceed the total PDF pages"
                );
            }

            // 5. Construir la entidad MedicalDocument.
            MedicalDocument document = new MedicalDocument();

            document.setOriginalName(extractOriginalName(file));
            document.setStorageName(storedPath.getFileName().toString());
            document.setMimeType("application/pdf");
            document.setBytesSize(file.getSize());
            document.setQuantityPage(quantityPage);
            document.setHashSha256(hashSha256);
            document.setSourcePath(storedPath.toString());
            document.setProcessPath(null);
            document.setRegisterDate(Instant.now());

            // 6. Guardar el documento.
            return medicalDocumentService.save(document);

        } catch (IOException | RuntimeException exception) {

            // Eliminar el archivo físico si el registro falla.
            try {
                Files.deleteIfExists(storedPath);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw exception;
        }
    }

    @Override
    @Transactional
    public MedicalDocument registerDocument(Path filePath) throws IOException {

        if (filePath == null
                || !Files.isRegularFile(filePath)
                || !Files.isReadable(filePath)) {
            throw new IllegalArgumentException(
                    "Source file does not exist or cannot be read"
            );
        }

        Path storedPath = filePath.toAbsolutePath().normalize();

        if (!storedPath.getFileName().toString()
                .toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IllegalArgumentException(
                    "Only PDF files are allowed"
            );
        }

        String hashSha256 = fileHashService.calculateSha256(storedPath);

        List<MedicalDocument> existingDocuments =
                medicalDocumentService.findByHashSha256(hashSha256);

        if (!existingDocuments.isEmpty()) {
            throw new IllegalStateException(
                    "Document already registered with the same SHA-256 hash"
            );
        }

        Integer quantityPage;

        try (PDDocument pdfDocument = Loader.loadPDF(storedPath.toFile())) {
            quantityPage = pdfDocument.getNumberOfPages();
        }

        if (quantityPage <= 0) {
            throw new IllegalArgumentException(
                    "PDF document does not contain pages"
            );
        }

        MedicalDocument document = new MedicalDocument();

        document.setOriginalName(storedPath.getFileName().toString());
        document.setStorageName(storedPath.getFileName().toString());
        document.setMimeType("application/pdf");
        document.setBytesSize(Files.size(storedPath));
        document.setQuantityPage(quantityPage);
        document.setHashSha256(hashSha256);
        document.setSourcePath(storedPath.toString());
        document.setProcessPath(null);
        document.setRegisterDate(Instant.now());

        return medicalDocumentService.save(document);
    }

    private String extractOriginalName(MultipartFile file) {

        String originalName = file.getOriginalFilename();

        if (originalName == null || originalName.isBlank()) {
            return "document.pdf";
        }

        originalName = originalName.replace("\\", "/");

        return originalName.substring(
                originalName.lastIndexOf('/') + 1
        );
    }
}