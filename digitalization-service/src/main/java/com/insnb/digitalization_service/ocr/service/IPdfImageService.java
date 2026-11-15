package com.insnb.digitalization_service.ocr.service;

import com.insnb.digitalization_service.ocr.dto.util.BatchGenerateImage;

import java.io.IOException;
import java.nio.file.Path;

public interface IPdfImageService {

    BatchGenerateImage convertPages(
            Path pdfPath,
            Integer initialPage,
            Integer finalPage
    ) throws IOException;

}
