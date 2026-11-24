package com.insnb.digitalization_service.integration.service;

import com.insnb.digitalization_service.ai.entity.FieldExtracted;
import com.insnb.digitalization_service.ai.service.IFieldExtractedService;
import com.insnb.digitalization_service.integration.client.DocumentIntegrationClient;
import com.insnb.digitalization_service.integration.dto.DocumentIntegrationRequestDTO;
import com.insnb.digitalization_service.integration.dto.DocumentIntegrationResponseDTO;
import com.insnb.digitalization_service.integration.dto.ExtractedFieldIntegrationDTO;
import com.insnb.digitalization_service.processing.entity.JobProcess;
import com.insnb.digitalization_service.processing.service.IJobProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentIntegrationService {

    private final IJobProcessService<JobProcess> jobProcessService;
    private final IFieldExtractedService<FieldExtracted> fieldExtractedService;
    private final DocumentIntegrationClient documentIntegrationClient;

    public DocumentIntegrationResponseDTO integrateDocument(UUID jobId) {

        // 1. Retrieve the OCR job.
        JobProcess job = jobProcessService.findWithMedicalDocumentById(jobId)
                .orElseThrow(() -> new IllegalStateException("Job not found: " + jobId));

        if (!"COMPLETED".equals(job.getStatus())) {
            throw new IllegalStateException(
                    "OCR job is not completed: " + jobId
            );
        }

        // 2. Retrieve the associated medical document.
        var document = job.getMedicalDocument();

        log.info(
                "Processed path loaded for integration. DocumentId: {}, Path: {}",
                document.getId(),
                document.getProcessPath()
        );

        if (document == null) {
            throw new IllegalStateException(
                    "Medical document not found for JobId: " + jobId
            );
        }

        if (document.getProcessPath() == null
                || document.getProcessPath().isBlank()) {
            throw new IllegalStateException(
                    "Processed document path is not available. JobId: " + jobId
            );
        }

        // 3. Retrieve the extracted fields.
        List<FieldExtracted> extractedFields =
                fieldExtractedService.findByJob(jobId);

        if (extractedFields == null || extractedFields.isEmpty()) {
            throw new IllegalStateException(
                    "No extracted fields found. JobId: " + jobId
            );
        }

        // 4. Build the integration field list.
        List<ExtractedFieldIntegrationDTO> fields =
                extractedFields.stream()
                        .map(field -> ExtractedFieldIntegrationDTO.builder()
                                .fieldName(field.getFieldName())
                                .value(
                                        field.getNormalizedValue() != null
                                                ? field.getNormalizedValue()
                                                : field.getOriginalValue()
                                )
                                .confidence(
                                        field.getConfidence() != null
                                                ? field.getConfidence().doubleValue()
                                                : null
                                )
                                .pageNumber(field.getPageNumber())
                                .build()
                        )
                        .toList();

        // 5. Obtain the processed file name.
        String processedFileName = Path.of(document.getProcessPath())
                .getFileName()
                .toString();

        // 6. Build the integration request.
        DocumentIntegrationRequestDTO request =
                DocumentIntegrationRequestDTO.builder()
                        .documentId(document.getId())
                        .jobId(job.getId())
                        .originalFileName(document.getOriginalName())
                        .processedFileName(processedFileName)
                        .hashSha256(document.getHashSha256())
                        .extractedFields(fields)
                        .build();

        // 7. Send the information to Stage 2.
        log.info(
                "Sending document integration request. DocumentId: {}, JobId: {}",
                document.getId(),
                jobId
        );

        DocumentIntegrationResponseDTO response =
                documentIntegrationClient.integrateDocument(request);

        if (response == null) {
            throw new IllegalStateException(
                    "Empty integration response from Stage 2. DocumentId: "
                            + document.getId()
            );
        }

        log.info(
                "Document integration response received. DocumentId: {}, Status: {}",
                document.getId(),
                response.getStatus()
        );

        return response;
    }
}