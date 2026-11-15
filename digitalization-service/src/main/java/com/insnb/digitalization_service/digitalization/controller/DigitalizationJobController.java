package com.insnb.digitalization_service.digitalization.controller;

import com.insnb.digitalization_service.digitalization.dto.request.DigitalizationJobRequestDTO;
import com.insnb.digitalization_service.digitalization.dto.response.DigitalizationJobResponseDTO;
import com.insnb.digitalization_service.digitalization.service.IDigitalizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/digitalization/jobs")
@RequiredArgsConstructor
public class DigitalizationJobController {

    private final IDigitalizationService digitalizationService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DigitalizationJobResponseDTO> createJob(
            @RequestPart("file") MultipartFile file,
            @Valid @ModelAttribute DigitalizationJobRequestDTO request
    ) throws IOException {

        UUID jobId = digitalizationService.createDigitalizationJob(
                file,
                request.getPagesToProcess(),
                request.getPagesByBatch(),
                request.getRangeConfidence(),
                request.getPriority(),
                null
        );

        DigitalizationJobResponseDTO response = new DigitalizationJobResponseDTO(
                jobId,
                "PENDING",
                "Digitalization job registered successfully"
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
