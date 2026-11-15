package com.insnb.digitalization_service.ocr.service.impl;

import com.insnb.digitalization_service.ocr.dto.util.BatchGenerateImage;
import com.insnb.digitalization_service.ocr.service.IPdfImageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class PdfImageServiceImpl implements IPdfImageService {

    private final Integer dpi;
    private final Path tempDirectory;

    public PdfImageServiceImpl(
            @Value("${ocr.conversion.dpi:200}") Integer dpi,
            @Value("${ocr.conversion.temp-directory}") String tempDirectory) {

        this.dpi = dpi;
        this.tempDirectory = Path.of(tempDirectory);
    }

    @Override
    public BatchGenerateImage convertPages(
            Path pdfPath,
            Integer initialPage,
            Integer finalPage) throws IOException {

        validateInput(pdfPath, initialPage, finalPage);

        Files.createDirectories(tempDirectory);

        Path batchDirectory = Files.createTempDirectory(
                tempDirectory,
                "ocr-" + UUID.randomUUID() + "-"
        );

        Map<String, Path> images = new LinkedHashMap<>();

        try (PDDocument document = Loader.loadPDF(pdfPath.toFile())) {

            int totalPdfPages = document.getNumberOfPages();

            if (initialPage > totalPdfPages) {
                throw new IllegalArgumentException(
                        "La página inicial supera el total de páginas del PDF."
                );
            }

            int effectiveFinalPage = Math.min(
                    finalPage,
                    totalPdfPages
            );

            PDFRenderer renderer = new PDFRenderer(document);

            for (int pageNumber = initialPage;
                 pageNumber <= effectiveFinalPage;
                 pageNumber++) {

                int pageIndex = pageNumber - 1;

                String filePartName = "page_" + pageNumber;

                Path imagePath = batchDirectory.resolve(
                        filePartName + ".jpg"
                );

                BufferedImage image = renderer.renderImageWithDPI(
                        pageIndex,
                        dpi,
                        ImageType.RGB
                );

                try {
                    boolean generated = ImageIO.write(
                            image,
                            "jpg",
                            imagePath.toFile()
                    );

                    if (!generated) {
                        throw new IOException(
                                "No se pudo generar la imagen de la página "
                                        + pageNumber
                        );
                    }
                } finally {
                    image.flush();
                }

                images.put(filePartName, imagePath);
            }

            if (images.isEmpty()) {
                throw new IOException(
                        "No se generaron imágenes para el documento."
                );
            }

            log.info(
                    "Conversión PDF completada. Páginas generadas: {}, DPI: {}",
                    images.size(),
                    dpi
            );

            return new BatchGenerateImage(
                    batchDirectory,
                    images
            );

        } catch (Exception ex) {

            deleteTemporaryDirectory(batchDirectory);

            if (ex instanceof IOException ioException) {
                throw ioException;
            }

            throw new IOException(
                    "Error durante la conversión del PDF a imágenes.",
                    ex
            );
        }
    }

    private void validateInput(
            Path pdfPath,
            Integer initialPage,
            Integer finalPage) {

        if (pdfPath == null || !Files.isRegularFile(pdfPath)) {
            throw new IllegalArgumentException(
                    "El archivo PDF no existe."
            );
        }

        if (!pdfPath.getFileName()
                .toString()
                .toLowerCase()
                .endsWith(".pdf")) {
            throw new IllegalArgumentException(
                    "El archivo proporcionado no es un PDF."
            );
        }

        if (initialPage == null || initialPage <= 0) {
            throw new IllegalArgumentException(
                    "La página inicial debe ser mayor que cero."
            );
        }

        if (finalPage == null || finalPage < initialPage) {
            throw new IllegalArgumentException(
                    "El rango de páginas es inválido."
            );
        }

        if (dpi == null || dpi <= 0) {
            throw new IllegalStateException(
                    "La resolución DPI debe ser mayor que cero."
            );
        }
    }

    private void deleteTemporaryDirectory(Path directory) {

        try {

            if (Files.exists(directory)) {

                try (var files = Files.list(directory)) {

                    for (Path file : files.toList()) {
                        Files.deleteIfExists(file);
                    }
                }

                Files.deleteIfExists(directory);
            }

        } catch (IOException ex) {

            log.error(
                    "No se pudo limpiar el directorio temporal: {}",
                    directory,
                    ex
            );
        }
    }


}
