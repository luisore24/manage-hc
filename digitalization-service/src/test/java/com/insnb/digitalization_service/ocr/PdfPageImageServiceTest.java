package com.insnb.digitalization_service.ocr;


import com.insnb.digitalization_service.ocr.dto.util.BatchGenerateImage;
import com.insnb.digitalization_service.ocr.service.impl.PdfImageServiceImpl;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class PdfPageImageServiceTest {

    @TempDir
    Path tempDirectory;

    private Path createPdf(int totalPages) throws Exception {

        Path pdfPath = tempDirectory.resolve("test-document.pdf");

        try (PDDocument document = new PDDocument()) {

            for (int i = 0; i < totalPages; i++) {
                document.addPage(new PDPage());
            }

            document.save(pdfPath.toFile());
        }

        return pdfPath;
    }

    @Test
    void shouldConvertOnlyRequestedPages() throws Exception {

        Path pdfPath = createPdf(10);

        PdfImageServiceImpl service =
                new PdfImageServiceImpl(
                        200,
                        tempDirectory.resolve("ocr-temp").toString()
                );

        Path generatedDirectory;

        try (BatchGenerateImage batch =
                     service.convertPages(pdfPath, 1,2)) {

            generatedDirectory = batch.getDirectory();

            assertEquals(
                    2,
                    batch.getImagesByPartName().size()
            );

            assertTrue(
                    Files.exists(
                            batch.getImagesByPartName().get("page_1")
                    )
            );

            assertTrue(
                    Files.exists(
                            batch.getImagesByPartName().get("page_2")
                    )
            );

            BufferedImage image = ImageIO.read(
                    batch.getImagesByPartName().get("page_1").toFile()
            );

            assertNotNull(image);
            assertTrue(image.getWidth() > 0);
            assertTrue(image.getHeight() > 0);

            image.flush();
        }

        // Comprobar que se eliminaron las imágenes temporales.
        assertFalse(Files.exists(generatedDirectory));

        // El PDF original debe conservarse.
        assertTrue(Files.exists(pdfPath));
    }

    @Test
    void shouldNotExceedTotalPdfPages() throws Exception {

        Path pdfPath = createPdf(3);

        PdfImageServiceImpl service =
                new PdfImageServiceImpl(
                        200,
                        tempDirectory.resolve("ocr-temp").toString()
                );

        try (BatchGenerateImage batch =
                     service.convertPages(pdfPath, 3,5)) {

            assertEquals(
                    3,
                    batch.getImagesByPartName().size()
            );
        }
    }

}
