package com.insnb.digitalization_service.ai.messaging;

import com.insnb.digitalization_service.ai.client.ClientAIOllama;
import com.insnb.digitalization_service.ai.dto.*;
import com.insnb.digitalization_service.ai.entity.AIProcess;
import com.insnb.digitalization_service.ai.entity.FieldExtracted;
import com.insnb.digitalization_service.ai.service.IAIProcessService;
import com.insnb.digitalization_service.ai.service.IFieldExtractedService;
import com.insnb.digitalization_service.ai.service.impl.AIExtractionValidator;
import com.insnb.digitalization_service.ai.service.impl.AIPromptBuilder;
import com.insnb.digitalization_service.ai.service.impl.AIResponseParser;
import com.insnb.digitalization_service.collector.config.RabbitMQConfig;
import com.insnb.digitalization_service.ocr.entity.ResultPageOCR;
import com.insnb.digitalization_service.ocr.service.IResultPageOCRService;
import com.insnb.digitalization_service.processing.entity.JobProcess;
import com.insnb.digitalization_service.processing.service.IJobProcessService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class AIMessageConsumer {

    private final IJobProcessService<JobProcess> jobProcessService;
    private final IAIProcessService aiProcessService;
    private final IResultPageOCRService<ResultPageOCR> resultPageOCRService;
    private final AIPromptBuilder aiPromptBuilder;
    private final ClientAIOllama clientAIOllama;
    private final AIResponseParser aiResponseParser;
    private final AIExtractionValidator aiExtractionValidator;
    private final IFieldExtractedService<FieldExtracted> fieldExtractedService;

    @RabbitListener(
            queues = RabbitMQConfig.AI_QUEUE,
            containerFactory = "aiListenerContainerFactory"
    )
    public void receive(AIMessageDTO message) {

        UUID jobId = message.getJobId();

        log.info("AI processing message received. JobId: {}", jobId);

        // 1. Validate that the OCR job exists.
        JobProcess job = jobProcessService.findById(jobId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Job not found: " + jobId
                        )
                );

        // 2. Validate that OCR has been completed.
        if (!"COMPLETED".equals(job.getStatus())) {
            throw new IllegalStateException(
                    "OCR job is not completed. JobId: " + jobId
            );
        }

        log.info("OCR job validated successfully. JobId: {}", jobId);

        // 3. Retrieve and validate the first OCR page.
        List<ResultPageOCR> ocrResults =
                resultPageOCRService.findByJobId(jobId);

        ResultPageOCR firstPage = ocrResults.stream()
                .filter(result -> result.getPageNumber() == 1)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "OCR result for page 1 was not found. JobId: " + jobId
                        )
                );

        String ocrText = firstPage.getTextComplete();

        if (ocrText == null || ocrText.isBlank()) {
            throw new IllegalStateException(
                    "OCR text is empty for page 1. JobId: " + jobId
            );
        }

        // 4. Retrieve or create the AI process.
        AIProcess aiProcess = aiProcessService
                .findByJobId(jobId)
                .orElseGet(() -> aiProcessService.createProcess(
                        jobId,
                        null
                ));

        log.info(
                "AI process retrieved or created. ProcessId: {}, Status: {}",
                aiProcess.getId(),
                aiProcess.getStatus()
        );

        // 5. Skip processes that are already running or completed.
        if ("COMPLETED".equals(aiProcess.getStatus())) {
            log.info(
                    "AI process already completed. Skipping. ProcessId: {}",
                    aiProcess.getId()
            );
            return;
        }

        if ("PROCESSING".equals(aiProcess.getStatus())) {
            log.info(
                    "AI process is already running. Skipping. ProcessId: {}",
                    aiProcess.getId()
            );
            return;
        }

        // 6. Start the AI process.
        try {
            aiProcess = aiProcessService.startProcess(aiProcess.getId());

        } catch (IllegalStateException exception) {

            log.info(
                    "AI process could not be started. ProcessId: {}. Reason: {}",
                    aiProcess.getId(),
                    exception.getMessage()
            );

            return;
        }

        log.info(
                "AI process started. ProcessId: {}, Attempt: {}",
                aiProcess.getId(),
                aiProcess.getAttemptCount()
        );

        // 7. Build the prompt and execute AI processing.
        try {

            String prompt =
                    aiPromptBuilder.buildPatientDataExtractionPrompt(ocrText);

            log.info(
                    "AI prompt prepared successfully. ProcessId: {}, OCR characters: {}",
                    aiProcess.getId(),
                    ocrText.length()
            );

            // 8. Send the prompt to Ollama and parse its response.
            RequestOllamaDTO request = RequestOllamaDTO.builder()
                    .prompt(prompt)
                    .build();

            ResponseOllamaDTO response = clientAIOllama.generate(request);

            if (response == null
                    || response.getResponse() == null
                    || response.getResponse().isBlank()) {

                throw new IllegalStateException(
                        "Ollama returned an empty response. ProcessId: "
                                + aiProcess.getId()
                );
            }

            log.info(
                    "AI response received successfully. ProcessId: {}, Model: {}, Tokens: {}",
                    aiProcess.getId(),
                    response.getModel(),
                    response.getEvalCount()
            );

            // 9. Convert the JSON response into the extraction DTO.
            PatientDataExtractionDTO extractedData =
                    aiResponseParser.parse(response.getResponse());

            log.info(
                    "AI response parsed successfully. ProcessId: {}",
                    aiProcess.getId()
            );

            // 10. Validate the extracted patient data.
            aiExtractionValidator.validate(extractedData);

            log.info(
                    "AI extraction validated successfully. ProcessId: {}",
                    aiProcess.getId()
            );

            // 11. Persist the extracted patient data.
            persistExtractedFields(job, firstPage, extractedData);

            // 12. Mark the AI process as completed.
            aiProcessService.completeProcess(aiProcess.getId());

            log.info(
                    "AI processing completed successfully. ProcessId: {}",
                    aiProcess.getId()
            );

        } catch (Exception exception) {

            log.error(
                    "AI processing failed. ProcessId: {}. Error: {}",
                    aiProcess.getId(),
                    exception.getMessage()
            );

            aiProcessService.failProcess(
                    aiProcess.getId(),
                    exception.getMessage()
            );

            throw new IllegalStateException(
                    "AI processing failed for process: " + aiProcess.getId(),
                    exception
            );
        }
    }

    private FieldExtracted buildExtractedField(
            JobProcess job,
            ResultPageOCR firstPage,
            String fieldName,
            ExtractedFieldDTO field
    ) {

        boolean hasValue = field != null
                && field.getValue() != null
                && !field.getValue().isBlank();

        BigDecimal confidence = BigDecimal.ZERO;

        if (hasValue) {
            if (field.getConfidence() == null) {
                throw new IllegalArgumentException(
                        "Confidence is required for extracted field: " + fieldName
                );
            }

            confidence = BigDecimal.valueOf(field.getConfidence());
        }

        return FieldExtracted.builder()
                .job(job)
                .resultPageOCR(firstPage)
                .fieldName(fieldName)
                .originalValue(hasValue ? field.getValue() : null)
                .normalizedValue(hasValue ? field.getValue() : null)
                .confidence(confidence)
                .pageNumber(hasValue ? firstPage.getPageNumber() : null)
                .build();
    }

    private void persistExtractedFields(
            JobProcess job,
            ResultPageOCR firstPage,
            PatientDataExtractionDTO extractedData
    ) {

        List<FieldExtracted> fields = new ArrayList<>();

        addField(fields, job, firstPage, "nombres", extractedData.getNombres());
        addField(fields, job, firstPage, "apellidos", extractedData.getApellidos());
        addField(fields, job, firstPage, "anioNacimiento", extractedData.getAnioNacimiento());
        addField(fields, job, firstPage, "fechaNacimiento", extractedData.getFechaNacimiento());
        addField(fields, job, firstPage, "edad", extractedData.getEdad());
        addField(fields, job, firstPage, "fechaReferenciaEdad", extractedData.getFechaReferenciaEdad());
        addField(fields, job, firstPage, "tipoDocumento", extractedData.getTipoDocumento());
        addField(fields, job, firstPage, "numeroDocumento", extractedData.getNumeroDocumento());
        addField(fields, job, firstPage, "numeroHistoriaClinica", extractedData.getNumeroHistoriaClinica());

        fieldExtractedService.replaceByJob(job.getId(), fields);

        log.info(
                "AI extracted fields persisted successfully. JobId: {}, Expected fields: {}, Persisted fields: {}",
                job.getId(),
                9,
                fields.size()
        );
    }

    private void addField(
            List<FieldExtracted> fields,
            JobProcess job,
            ResultPageOCR firstPage,
            String fieldName,
            ExtractedFieldDTO field
    ) {

        FieldExtracted extractedField =
                buildExtractedField(job, firstPage, fieldName, field);

        fields.add(extractedField);
    }
}