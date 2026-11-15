package com.insnb.digitalization_service.ocr.service.impl;

import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.ocr.client.PythonOCRClient;
import com.insnb.digitalization_service.ocr.dto.request.BatchOCRRequestDTO;
import com.insnb.digitalization_service.ocr.dto.request.PageOCRRequestDTO;
import com.insnb.digitalization_service.ocr.dto.response.BatchOCRResponseDTO;
import com.insnb.digitalization_service.ocr.dto.util.BatchGenerateImage;
import com.insnb.digitalization_service.ocr.entity.ResultPageOCR;
import com.insnb.digitalization_service.ocr.service.IOCRIntegrationService;
import com.insnb.digitalization_service.ocr.service.IPdfImageService;
import com.insnb.digitalization_service.ocr.service.IResultPageOCRService;
import com.insnb.digitalization_service.processing.entity.BatchProcess;
import com.insnb.digitalization_service.processing.entity.ExecutionProcess;
import com.insnb.digitalization_service.processing.entity.IncidentProcess;
import com.insnb.digitalization_service.processing.entity.JobProcess;
import com.insnb.digitalization_service.processing.service.IBatchProcessService;
import com.insnb.digitalization_service.processing.service.IExecutionProcessService;
import com.insnb.digitalization_service.processing.service.IIncidentProcessService;
import com.insnb.digitalization_service.processing.service.IJobProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OCRIntegrationServiceImpl implements IOCRIntegrationService {

    private final IBatchProcessService<BatchProcess> batchProcessService;
    private final IJobProcessService<JobProcess> jobProcessService;
    private final IExecutionProcessService<ExecutionProcess> executionProcessService;

    private final IPdfImageService pdfPageImageService;
    private final PythonOCRClient pythonOCRClient;

    private final IResultPageOCRService<ResultPageOCR> resultPageOCRService;
    private final IIncidentProcessService<IncidentProcess> incidentProcessService;

    private final ObjectMapper objectMapper;

    @Value("${digitalization.worker-id:local-worker}")
    private String workerId;

    @Override
    public void processBatch(UUID batchId) {

        // 1. Consultar el lote
        BatchProcess batch = batchProcessService.findById(batchId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Batch not found: " + batchId
                ));

        if (!"PENDING".equals(batch.getStatus())) {
            throw new IllegalStateException(
                    "Batch is not in PENDING status"
            );
        }

        JobProcess job = batch.getJob();

        if (job == null) {
            throw new IllegalStateException(
                    "Batch does not have an associated job"
            );
        }

        MedicalDocument document = job.getMedicalDocument();

        if (document == null) {
            throw new IllegalStateException(
                    "Job does not have an associated document"
            );
        }

        String pdfPath = document.getProcessPath();

        if (pdfPath == null || pdfPath.isBlank()) {
            pdfPath = document.getSourcePath();
        }

        if (pdfPath == null || pdfPath.isBlank()) {
            throw new IllegalStateException(
                    "Document does not have a valid PDF path"
            );
        }

        Path pdfFile = Path.of(pdfPath);

        if (!Files.isRegularFile(pdfFile)) {
            throw new IllegalStateException(
                    "PDF file does not exist: " + pdfPath
            );
        }

        String requestId = UUID.randomUUID().toString();

        ExecutionProcess execution = executionProcessService
                .createExecution(batch, requestId);

        try {

            // 1. Iniciar ejecución
            executionProcessService.startExecution(
                    execution.getId(),
                    workerId
            );

            // 2. Actualizar lote
            batch.setStatus("PROCESSING");
            batch.setBeginDate(Instant.now());
            batchProcessService.save(batch);

            // 3. Actualizar trabajo
            if (!"PROCESSING".equals(job.getStatus())) {
                job.setStatus("PROCESSING");

                if (job.getBeginDate() == null) {
                    job.setBeginDate(Instant.now());
                }

                jobProcessService.save(job);
            }

            // 4. Convertir PDF y enviar imágenes a Python OCR
            BatchOCRResponseDTO response;

            try (BatchGenerateImage generatedImages =
                         pdfPageImageService.convertPages(
                                 pdfFile,
                                 batch.getInitialPage(),
                                 batch.getFinalPage()
                         )) {

                List<PageOCRRequestDTO> pages = new ArrayList<>();

                for (int pageNumber = batch.getInitialPage();
                     pageNumber <= batch.getFinalPage();
                     pageNumber++) {

                    String partName = "page_" + pageNumber;

                    pages.add(PageOCRRequestDTO.builder()
                            .pageNumber(pageNumber)
                            .filePartName(partName)
                            .build());
                }

                BatchOCRRequestDTO request = BatchOCRRequestDTO.builder()
                        .requestId(requestId)
                        .documentId(document.getId().toString())
                        .batchId(batch.getId().toString())
                        .pages(pages)
                        .build();

                response = pythonOCRClient.processBatch(
                        request,
                        generatedImages.getImagesByPartName()
                );
            }

            // Las imágenes temporales ya fueron cerradas y eliminadas.

            // 5. Validar respuesta de Python
            if (response == null) {
                throw new IllegalStateException(
                        "Python OCR returned an empty response"
                );
            }

            if (!requestId.equals(response.getRequestId())
                    || !document.getId().toString().equals(response.getDocumentId())
                    || !batch.getId().toString().equals(response.getBatchId())) {

                throw new IllegalStateException(
                        "OCR response identifiers do not match the request"
                );
            }

            validateOCRResponse(response, batch);



            // 6. Convertir respuesta a resultados OCR
            List<ResultPageOCR> results = mapOCRPages(
                    response,
                    execution
            );

            log.info("Resultados OCR construidos: {}", results.size());

            // 7. Persistir resultados
            List<ResultPageOCR> savedResults =
                    resultPageOCRService.saveAll(results);

            log.info("Resultados OCR enviados al repositorio: {}", savedResults.size());

            // 8. Registrar incidencias de páginas fallidas
            registerPageIncidents(
                    response,
                    job,
                    batch,
                    execution
            );

            // 9. Finalizar ejecución y lote
            finalizeBatch(
                    response,
                    batch,
                    execution
            );

        } catch (Exception exception) {

            handleBatchFailure(
                    batch,
                    job,
                    execution,
                    exception
            );

            throw new RuntimeException(
                    "Error processing batch: " + batch.getId(),
                    exception
            );
        }
    }

    private List<ResultPageOCR> mapOCRPages(
            BatchOCRResponseDTO response,
            ExecutionProcess execution
    ) {

        List<ResultPageOCR> results = new ArrayList<>();

        for (var page : response.getPages()) {

            ResultPageOCR result = new ResultPageOCR();

            result.setExecution(execution);
            result.setPageNumber(page.getPageNumber());
            result.setStatus(page.getStatus());

            // Guardar el texto completo de la página
            String completeText = "";

            if (page.getLines() != null && !page.getLines().isEmpty()) {

                completeText = page.getLines().stream()
                        .map(line -> line.getText())
                        .filter(text -> text != null && !text.isBlank())
                        .collect(java.util.stream.Collectors.joining("\n"));
            }

            result.setTextComplete(completeText);

            // Guardar las líneas OCR como JSONB
            result.setLineOcr(objectMapper.valueToTree(page.getLines()));

            // Calcular confianza promedio
            if (page.getLines() != null && !page.getLines().isEmpty()) {

                var confidenceValues = page.getLines().stream()
                        .map(line -> line.getConfidence())
                        .filter(confidence -> confidence != null)
                        .toList();

                if (!confidenceValues.isEmpty()) {

                    BigDecimal averageConfidence = confidenceValues.stream()
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(
                                    BigDecimal.valueOf(confidenceValues.size()),
                                    4,
                                    java.math.RoundingMode.HALF_UP
                            );

                    result.setAverageConfidence(averageConfidence);
                }
            }

            result.setMotorOcr(response.getEngine());
            result.setVersionMotor(response.getEngineVersion());
            result.setProcessDate(Instant.now());

            results.add(result);
        }

        return results;
    }

    private void registerPageIncidents(
            BatchOCRResponseDTO response,
            JobProcess job,
            BatchProcess batch,
            ExecutionProcess execution
    ) {

        for (var page : response.getPages()) {

            if (!"FAILED".equalsIgnoreCase(page.getStatus())) {
                continue;
            }

            String errorMessage = page.getError();

            if (errorMessage == null || errorMessage.isBlank()) {
                errorMessage = "Error desconocido durante el procesamiento OCR de la página";
            }

            IncidentProcess incident = new IncidentProcess();

            incident.setJobProcess(job);
            incident.setBatchProcess(batch);
            incident.setExecutionProcess(execution);

            incident.setErrorCode("OCR_PAGE_FAILED");
            incident.setType("OCR_PAGE");
            incident.setSeverity("WARNING");

            incident.setMessage(
                    "Falló el procesamiento OCR de la página "
                            + page.getPageNumber() + ": " + errorMessage
            );

            incident.setDetail(
                    objectMapper.valueToTree(
                            Map.of(
                                    "pageNumber", page.getPageNumber(),
                                    "error", errorMessage
                            )
                    )
            );

            incident.setRetryable(true);
            incident.setSolved(false);

            incidentProcessService.registerIncident(incident);
        }
    }

    private void finalizeBatch(
            BatchOCRResponseDTO response,
            BatchProcess batch,
            ExecutionProcess execution
    ) {

        boolean hasSuccessfulPages = response.getPages().stream()
                .anyMatch(page ->
                        "COMPLETED".equalsIgnoreCase(page.getStatus())
                );

        Instant endDate = Instant.now();

        if (hasSuccessfulPages) {

            // Finalizar ejecución correctamente
            executionProcessService.completeExecution(execution.getId());

            // Finalizar lote correctamente
            batch.setStatus("COMPLETED");

        } else {

            // Finalizar ejecución con error
            executionProcessService.failExecution(
                    execution.getId(),
                    "Todas las páginas del lote fallaron durante el procesamiento OCR"
            );

            // Finalizar lote con error
            batch.setStatus("FAILED");
        }

        batch.setEndDate(endDate);

        batchProcessService.save(batch);
    }

    private void validateOCRResponse(
            BatchOCRResponseDTO response,
            BatchProcess batch
    ) {

        if (response.getPages() == null) {
            throw new IllegalStateException(
                    "La respuesta OCR no contiene la lista de páginas"
            );
        }

        int expectedPages = batch.getCountPage();

        if (response.getTotalPages() == null
                || response.getTotalPages() != expectedPages) {

            throw new IllegalStateException(
                    "La cantidad de páginas informada por Python no coincide con el lote"
            );
        }

        if (response.getPages().size() != expectedPages) {
            throw new IllegalStateException(
                    "La cantidad de resultados recibidos no coincide con las páginas solicitadas"
            );
        }

        java.util.Set<Integer> expectedPageNumbers =
                new java.util.HashSet<>();

        for (int pageNumber = batch.getInitialPage();
             pageNumber <= batch.getFinalPage();
             pageNumber++) {

            expectedPageNumbers.add(pageNumber);
        }

        java.util.Set<Integer> receivedPageNumbers =
                new java.util.HashSet<>();

        for (var page : response.getPages()) {

            if (page.getPageNumber() == null) {
                throw new IllegalStateException(
                        "Python devolvió una página sin número"
                );
            }

            if (!expectedPageNumbers.contains(page.getPageNumber())) {
                throw new IllegalStateException(
                        "Python devolvió una página fuera del rango solicitado: "
                                + page.getPageNumber()
                );
            }

            if (!receivedPageNumbers.add(page.getPageNumber())) {
                throw new IllegalStateException(
                        "Python devolvió una página duplicada: "
                                + page.getPageNumber()
                );
            }

            if (!"COMPLETED".equalsIgnoreCase(page.getStatus())
                    && !"FAILED".equalsIgnoreCase(page.getStatus())) {

                throw new IllegalStateException(
                        "Estado OCR no reconocido para la página "
                                + page.getPageNumber()
                );
            }
        }

        if (!receivedPageNumbers.equals(expectedPageNumbers)) {
            throw new IllegalStateException(
                    "Python no devolvió todas las páginas solicitadas"
            );
        }

        long completedPages = response.getPages().stream()
                .filter(page ->
                        "COMPLETED".equalsIgnoreCase(page.getStatus())
                )
                .count();

        long failedPages = response.getPages().stream()
                .filter(page ->
                        "FAILED".equalsIgnoreCase(page.getStatus())
                )
                .count();

        if (response.getProcessedPages() == null
                || response.getProcessedPages() != completedPages) {

            throw new IllegalStateException(
                    "El contador de páginas procesadas no coincide con los resultados recibidos"
            );
        }

        if (response.getFailedPages() == null
                || response.getFailedPages() != failedPages) {

            throw new IllegalStateException(
                    "El contador de páginas fallidas no coincide con los resultados recibidos"
            );
        }
    }

    private void handleBatchFailure(
            BatchProcess batch,
            JobProcess job,
            ExecutionProcess execution,
            Exception exception
    ) {

        Instant endDate = Instant.now();

        String errorMessage = exception.getMessage() != null
                ? exception.getMessage()
                : "Error desconocido durante el procesamiento del lote";

        // 1. Validar entidades necesarias
        if (job == null || batch == null || execution == null) {
            throw new IllegalStateException(
                    "Cannot register batch incident: required entities are missing"
            );
        }

        // 2. Marcar la ejecución como fallida si sigue procesándose
        executionProcessService.findById(execution.getId())
                .ifPresent(currentExecution -> {

                    if ("PROCESSING".equals(currentExecution.getStatus())) {

                        executionProcessService.failExecution(
                                currentExecution.getId(),
                                errorMessage
                        );
                    }
                });

        // 3. Marcar el lote como fallido si sigue procesándose
        if ("PROCESSING".equals(batch.getStatus())) {

            batch.setStatus("FAILED");
            batch.setEndDate(endDate);

            batchProcessService.save(batch);
        }

        // 4. Registrar incidencia general del lote
        IncidentProcess incident = new IncidentProcess();

        incident.setJobProcess(job);
        incident.setBatchProcess(batch);
        incident.setExecutionProcess(execution);

        incident.setErrorCode("OCR_BATCH_PROCESSING_ERROR");
        incident.setType("OCR_BATCH");
        incident.setSeverity("ERROR");

        incident.setMessage(errorMessage);

        incident.setDetail(
                objectMapper.valueToTree(
                        Map.of(
                                "exception", exception.getClass().getSimpleName(),
                                "message", errorMessage
                        )
                )
        );

        incident.setRetryable(true);
        incident.setSolved(false);

        incidentProcessService.registerIncident(incident);
    }

}



