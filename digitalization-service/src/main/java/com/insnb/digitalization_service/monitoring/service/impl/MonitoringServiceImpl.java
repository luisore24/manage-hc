package com.insnb.digitalization_service.monitoring.service.impl;

import com.insnb.digitalization_service.ai.entity.AIProcess;
import com.insnb.digitalization_service.ai.repository.AIProcessRepository;
import com.insnb.digitalization_service.ai.repository.FieldExtractedRepository;
import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.document.repository.MedicalDocumentRepository;
import com.insnb.digitalization_service.monitoring.dto.response.*;
import com.insnb.digitalization_service.monitoring.repository.MonitoringRepository;
import com.insnb.digitalization_service.monitoring.service.IMonitoringService;
import com.insnb.digitalization_service.processing.entity.BatchProcess;
import com.insnb.digitalization_service.processing.entity.ExecutionProcess;
import com.insnb.digitalization_service.processing.entity.JobProcess;
import com.insnb.digitalization_service.processing.repository.BatchProcessRepository;
import com.insnb.digitalization_service.processing.repository.ExecutionProcessRepository;
import com.insnb.digitalization_service.processing.repository.JobProcessRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MonitoringServiceImpl implements IMonitoringService {

    private final MonitoringRepository monitoringRepository;

    private final MedicalDocumentRepository medicalDocumentRepository;
    private final JobProcessRepository jobProcessRepository;
    private final BatchProcessRepository batchProcessRepository;
    private final AIProcessRepository aiProcessRepository;
    private final ExecutionProcessRepository executionProcessRepository;
    private final FieldExtractedRepository fieldExtractedRepository;

    @Override
    public DashboardResponse getDashboard() {

        return DashboardResponse.builder()
                .totalDocuments(monitoringRepository.countDocuments())
                .jobs(getJobSummary())
                .batches(getBatchSummary())
                .executions(getExecutionSummary())
                .aiProcesses(getAISummary())
                .build();
    }

    private StatusSummaryResponse getJobSummary() {

        return StatusSummaryResponse.builder()
                .pending(monitoringRepository.countJobsByStatus("PENDING"))
                .processing(monitoringRepository.countJobsByStatus("PROCESSING"))
                .completed(monitoringRepository.countJobsByStatus("COMPLETED"))
                .failed(monitoringRepository.countJobsByStatus("FAILED"))
                .build();
    }

    private StatusSummaryResponse getBatchSummary() {

        return StatusSummaryResponse.builder()
                .pending(monitoringRepository.countBatchesByStatus("PENDING"))
                .processing(monitoringRepository.countBatchesByStatus("PROCESSING"))
                .completed(monitoringRepository.countBatchesByStatus("COMPLETED"))
                .failed(monitoringRepository.countBatchesByStatus("FAILED"))
                .build();
    }

    private StatusSummaryResponse getExecutionSummary() {

        return StatusSummaryResponse.builder()
                .pending(monitoringRepository.countExecutionsByStatus("PENDING"))
                .processing(monitoringRepository.countExecutionsByStatus("PROCESSING"))
                .completed(monitoringRepository.countExecutionsByStatus("COMPLETED"))
                .failed(monitoringRepository.countExecutionsByStatus("FAILED"))
                .build();
    }

    private StatusSummaryResponse getAISummary() {

        return StatusSummaryResponse.builder()
                .pending(monitoringRepository.countAIProcessesByStatus("PENDING"))
                .processing(monitoringRepository.countAIProcessesByStatus("PROCESSING"))
                .completed(monitoringRepository.countAIProcessesByStatus("COMPLETED"))
                .failed(monitoringRepository.countAIProcessesByStatus("FAILED"))
                .build();
    }


    @Override
    public Page<DocumentMonitoringResponse> getDocuments(Pageable pageable) {

        // Limitar el tamaño máximo de página a 100 registros.
        Pageable pageRequest = PageRequest.of(
                pageable.getPageNumber(),
                Math.min(pageable.getPageSize(), 100),
                Sort.by(Sort.Direction.DESC, "registerDate")
        );

        // 1. Consultar documentos paginados.
        Page<MedicalDocument> documents =
                medicalDocumentRepository.findAll(pageRequest);

        if (documents.isEmpty()) {
            return Page.empty(pageRequest);
        }

        // 2. Obtener identificadores de documentos.
        Set<UUID> documentIds = documents.getContent()
                .stream()
                .map(MedicalDocument::getId)
                .collect(Collectors.toSet());

        // 3. Consultar todos los trabajos asociados.
        List<JobProcess> jobs =
                jobProcessRepository
                        .findByMedicalDocument_IdInOrderByRequestDateDesc(documentIds);

        // Agrupar trabajos por documento.
        Map<UUID, List<JobProcess>> jobsByDocument = jobs.stream()
                .collect(Collectors.groupingBy(
                        job -> job.getMedicalDocument().getId()
                ));

        // Seleccionar el trabajo más reciente de cada documento.
        Map<UUID, JobProcess> currentJobs = new HashMap<>();

        for (JobProcess job : jobs) {

            UUID documentId = job.getMedicalDocument().getId();

            currentJobs.putIfAbsent(documentId, job);
        }

        // 4. Consultar lotes de los trabajos vigentes.
        Set<UUID> jobIds = currentJobs.values()
                .stream()
                .map(JobProcess::getId)
                .collect(Collectors.toSet());

        List<BatchProcess> batches = jobIds.isEmpty()
                ? Collections.emptyList()
                : batchProcessRepository.findByJob_IdIn(jobIds);

        Map<UUID, List<BatchProcess>> batchesByJob = batches.stream()
                .collect(Collectors.groupingBy(
                        batch -> batch.getJob().getId()
                ));

        // 5. Consultar procesos de IA.
        List<AIProcess> aiProcesses = jobIds.isEmpty()
                ? Collections.emptyList()
                : aiProcessRepository.findByJob_IdIn(jobIds);

        Map<UUID, AIProcess> aiByJob = aiProcesses.stream()
                .collect(Collectors.toMap(
                        ai -> ai.getJob().getId(),
                        ai -> ai,
                        (first, second) -> first
                ));

        // 6. Consultar confianza promedio de IA por trabajo.
        Map<UUID, BigDecimal> confidenceByJob =
                getAverageConfidenceByJobIds(jobIds);

        // 7. Construir el DTO de cada documento.
        return documents.map(document -> {

            UUID documentId = document.getId();

            JobProcess currentJob = currentJobs.get(documentId);

            List<JobProcess> documentJobs =
                    jobsByDocument.getOrDefault(
                            documentId,
                            Collections.emptyList()
                    );

            if (currentJob == null) {

                return DocumentMonitoringResponse.builder()
                        .id(documentId)
                        .originalName(document.getOriginalName())
                        .registerDate(document.getRegisterDate())
                        .quantityPage(document.getQuantityPage())
                        .totalJobs((long) documentJobs.size())
                        .currentStatus("NOT_STARTED")
                        .ocrStatus("NOT_STARTED")
                        .aiStatus("NOT_STARTED")
                        .build();
            }

            UUID jobId = currentJob.getId();

            List<BatchProcess> jobBatches =
                    batchesByJob.getOrDefault(
                            jobId,
                            Collections.emptyList()
                    );

            AIProcess aiProcess = aiByJob.get(jobId);

            String ocrStatus = calculateOCRStatus(jobBatches);

            String aiStatus = aiProcess == null
                    ? "NOT_STARTED"
                    : normalizeStatus(aiProcess.getStatus());

            BigDecimal aiConfidence = "COMPLETED".equals(aiStatus)
                    ? confidenceByJob.get(jobId)
                    : null;

            String currentStatus = calculateCurrentStatus(
                    currentJob,
                    ocrStatus,
                    aiStatus,
                    document.getProcessPath()
            );

            return DocumentMonitoringResponse.builder()
                    .id(documentId)
                    .originalName(document.getOriginalName())
                    .registerDate(document.getRegisterDate())
                    .quantityPage(document.getQuantityPage())
                    .totalJobs((long) documentJobs.size())
                    .currentStatus(currentStatus)
                    .ocrStatus(ocrStatus)
                    .aiStatus(aiStatus)
                    .aiConfidence(aiConfidence)
                    .build();
        });
    }

    // =====================================================
    // OCR STATUS
    // =====================================================

    private String calculateOCRStatus(List<BatchProcess> batches) {

        if (batches.isEmpty()) {
            return "NOT_STARTED";
        }

        if (batches.stream().anyMatch(
                batch -> "PROCESSING".equals(
                        normalizeStatus(batch.getStatus())
                )
        )) {
            return "PROCESSING";
        }

        if (batches.stream().anyMatch(
                batch -> "FAILED".equals(
                        normalizeStatus(batch.getStatus())
                )
        )) {
            return "FAILED";
        }

        boolean allCompleted = batches.stream().allMatch(
                batch -> "COMPLETED".equals(
                        normalizeStatus(batch.getStatus())
                )
        );

        if (allCompleted) {
            return "COMPLETED";
        }

        return "PENDING";
    }


    private String calculateCurrentStatus(
            JobProcess job,
            String ocrStatus,
            String aiStatus,
            String processPath
    ) {

        String jobStatus = normalizeStatus(job.getStatus());

        if ("FAILED".equals(jobStatus)
                || "FAILED".equals(ocrStatus)
                || "FAILED".equals(aiStatus)) {
            return "FAILED";
        }

        if ("PROCESSING".equals(jobStatus)
                || "PROCESSING".equals(ocrStatus)
                || "PROCESSING".equals(aiStatus)) {
            return "PROCESSING";
        }

        if ("PENDING".equals(jobStatus)
                || "PENDING".equals(ocrStatus)) {
            return "PENDING";
        }

        boolean fileProcessed =
                processPath != null && !processPath.isBlank();

        if ("COMPLETED".equals(jobStatus)
                && "COMPLETED".equals(ocrStatus)
                && "COMPLETED".equals(aiStatus)
                && fileProcessed) {
            return "COMPLETED";
        }

        return "PROCESSING";
    }


    private String normalizeStatus(Object status) {

        return status == null
                ? null
                : status.toString().toUpperCase(Locale.ROOT);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentMonitoringDetailResponse getDocumentDetail(UUID documentId) {

        // 1. Buscar documento
        MedicalDocument document = medicalDocumentRepository
                .findById(documentId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe un documento con ID: " + documentId
                ));

        // 2. Obtener todos los trabajos del documento
        List<JobProcess> jobs =
                jobProcessRepository
                        .findByMedicalDocument_IdOrderByRequestDateDesc(documentId);

        if (jobs.isEmpty()) {
            return DocumentMonitoringDetailResponse.builder()
                    .id(document.getId())
                    .originalName(document.getOriginalName())
                    .mimeType(document.getMimeType())
                    .bytesSize(document.getBytesSize())
                    .quantityPage(document.getQuantityPage())
                    .registerDate(toText(document.getRegisterDate()))
                    .currentStatus("NOT_STARTED")
                    .totalJobs(0L)
                    .jobs(List.of())
                    .build();
        }

        // 3. Obtener identificadores de trabajos
        List<UUID> jobIds = jobs.stream()
                .map(JobProcess::getId)
                .toList();

        // Obtener confianza promedio de IA por trabajo.
        Map<UUID, BigDecimal> confidenceByJob =
                getAverageConfidenceByJobIds(jobIds);

        // 4. Obtener todos los lotes de esos trabajos
        List<BatchProcess> batches =
                batchProcessRepository.findByJob_IdIn(jobIds);

        List<UUID> batchIds = batches.stream()
                .map(BatchProcess::getId)
                .toList();

        // 5. Obtener intentos de ejecución de los lotes
        List<ExecutionProcess> executions = batchIds.isEmpty()
                ? List.of()
                : executionProcessRepository.findByBatch_IdIn(batchIds);

        // 6. Obtener procesos de IA de los trabajos
        List<AIProcess> aiProcesses =
                aiProcessRepository.findByJob_IdIn(jobIds);

        // 7. Agrupar lotes por trabajo
        Map<UUID, List<BatchProcess>> batchesByJob =
                batches.stream().collect(Collectors.groupingBy(
                        batch -> batch.getJob().getId()
                ));

        // 8. Agrupar ejecuciones por lote
        Map<UUID, List<ExecutionProcess>> executionsByBatch =
                executions.stream().collect(Collectors.groupingBy(
                        execution -> execution.getBatch().getId()
                ));

        // 9. Agrupar procesos IA por trabajo
        Map<UUID, List<AIProcess>> aiByJob =
                aiProcesses.stream().collect(Collectors.groupingBy(
                        ai -> ai.getJob().getId()
                ));

        // 10. Construir respuesta de cada trabajo
        List<JobDetailResponse> jobResponses = jobs.stream()
                .map(job -> {

                    List<BatchProcess> jobBatches =
                            batchesByJob.getOrDefault(job.getId(), List.of());

                    List<BatchDetailResponse> batchResponses =
                            jobBatches.stream()
                                    .sorted(Comparator.comparing(
                                            BatchProcess::getNumberBactch
                                    ))
                                    .map(batch -> {

                                        List<ExecutionDetailResponse> executionResponses =
                                                executionsByBatch.getOrDefault(
                                                                batch.getId(),
                                                                List.of()
                                                        ).stream()
                                                        .sorted(Comparator.comparing(
                                                                ExecutionProcess::getTryNumber
                                                        ))
                                                        .map(this::toExecutionResponse)
                                                        .toList();

                                        return BatchDetailResponse.builder()
                                                .id(batch.getId())
                                                .numberBatch(batch.getNumberBactch())
                                                .initialPage(batch.getInitialPage())
                                                .finalPage(batch.getFinalPage())
                                                .countPage(batch.getCountPage())
                                                .status(normalizeStatus(batch.getStatus()))
                                                .creationDate(toText(batch.getCreationDate()))
                                                .beginDate(toText(batch.getBeginDate()))
                                                .endDate(toText(batch.getEndDate()))
                                                .executions(executionResponses)
                                                .build();
                                    })
                                    .toList();

                    List<AIProcess> jobAIProcesses =
                            aiByJob.getOrDefault(job.getId(), List.of());

                    String aiStatus = resolveAIStatus(jobAIProcesses);

                    BigDecimal aiConfidence = "COMPLETED".equals(aiStatus)
                            ? confidenceByJob.get(job.getId())
                            : null;

                    return JobDetailResponse.builder()
                            .id(job.getId())
                            .source(toText(job.getSource()))
                            .status(normalizeStatus(job.getStatus()))
                            .pagesToProcess(job.getPagesToProcess())
                            .pagesByBatch(job.getPagesByBatch())
                            .priority(job.getPriority())
                            .requestDate(toText(job.getRequestDate()))
                            .beginDate(toText(job.getBeginDate()))
                            .endDate(toText(job.getEndDate()))
                            .aiStatus(aiStatus)
                            .aiConfidence(aiConfidence)
                            .batches(batchResponses)
                            .build();
                })
                .toList();

        // 11. Determinar estado general del documento
        String currentStatus = resolveDocumentStatus(jobs);

        return DocumentMonitoringDetailResponse.builder()
                .id(document.getId())
                .originalName(document.getOriginalName())
                .mimeType(document.getMimeType())
                .bytesSize(document.getBytesSize())
                .quantityPage(document.getQuantityPage())
                .registerDate(toText(document.getRegisterDate()))
                .currentStatus(currentStatus)
                .totalJobs((long) jobs.size())
                .jobs(jobResponses)
                .build();


    }

    private ExecutionDetailResponse toExecutionResponse(
            ExecutionProcess execution
    ) {

        return ExecutionDetailResponse.builder()
                .id(execution.getId())
                .tryNumber(execution.getTryNumber())
                .requestIdExtern(execution.getRequestIdExtern())
                .status(normalizeStatus(execution.getStatus()))
                .workerId(execution.getWorkerId())
                .beginDate(toText(execution.getBeginDate()))
                .endDate(toText(execution.getEndDate()))
                .durationMs(execution.getDurationMs())
                .errorMessage(execution.getErrorMessage())
                .build();
    }

    private String toText(Object value) {
        return value == null ? null : value.toString();
    }


    private String resolveAIStatus(List<AIProcess> processes) {

        if (processes.isEmpty()) {
            return "NOT_STARTED";
        }

        boolean processing = processes.stream()
                .anyMatch(p -> "PROCESSING".equals(normalizeStatus(p.getStatus())));

        boolean failed = processes.stream()
                .anyMatch(p -> "FAILED".equals(normalizeStatus(p.getStatus())));

        boolean pending = processes.stream()
                .anyMatch(p -> "PENDING".equals(normalizeStatus(p.getStatus())));

        boolean allCompleted = processes.stream()
                .allMatch(p -> "COMPLETED".equals(normalizeStatus(p.getStatus())));

        if (processing) return "PROCESSING";
        if (failed) return "FAILED";
        if (pending) return "PENDING";
        if (allCompleted) return "COMPLETED";

        return "UNKNOWN";
    }

    private String resolveDocumentStatus(List<JobProcess> jobs) {

        if (jobs.isEmpty()) {
            return "NOT_STARTED";
        }

        // El primer trabajo es el más reciente según requestDate DESC.
        JobProcess latestJob = jobs.get(0);

        return normalizeStatus(latestJob.getStatus());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentErrorResponse> getDocumentErrors() {

        List<DocumentErrorResponse> errors = new ArrayList<>();

        // =====================================================
        // 1. OBTENER LOTES OCR FALLIDOS
        // =====================================================

        List<BatchProcess> failedBatches =
                batchProcessRepository.findByStatus("FAILED");

        if (!failedBatches.isEmpty()) {

            List<UUID> batchIds = failedBatches.stream()
                    .map(BatchProcess::getId)
                    .toList();

            // Obtener todos los intentos de ejecución de esos lotes.
            List<ExecutionProcess> executions =
                    executionProcessRepository.findByBatch_IdIn(batchIds);

            // Agrupar ejecuciones por lote.
            Map<UUID, List<ExecutionProcess>> executionsByBatch =
                    executions.stream()
                            .collect(Collectors.groupingBy(
                                    execution -> execution.getBatch().getId()
                            ));

            for (BatchProcess batch : failedBatches) {

                List<ExecutionProcess> batchExecutions =
                        executionsByBatch.getOrDefault(
                                batch.getId(),
                                Collections.emptyList()
                        );

                // Seleccionar el último intento registrado.
                ExecutionProcess latestExecution = batchExecutions.stream()
                        .max(Comparator.comparing(
                                ExecutionProcess::getTryNumber,
                                Comparator.nullsFirst(Comparator.naturalOrder())
                        ))
                        .orElse(null);

                JobProcess job = batch.getJob();
                MedicalDocument document = job.getMedicalDocument();

                errors.add(DocumentErrorResponse.builder()
                        .documentId(document.getId())
                        .originalName(document.getOriginalName())
                        .jobId(job.getId())
                        .stage("OCR")
                        .batchId(batch.getId())
                        .batchNumber(batch.getNumberBactch())
                        .executionId(latestExecution != null
                                ? latestExecution.getId() : null)
                        .attemptNumber(latestExecution != null
                                ? latestExecution.getTryNumber() : null)
                        .workerId(latestExecution != null
                                ? latestExecution.getWorkerId() : null)
                        .status(normalizeStatus(batch.getStatus()))
                        .errorMessage(latestExecution != null
                                ? latestExecution.getErrorMessage() : null)
                        .beginDate(latestExecution != null
                                ? toText(latestExecution.getBeginDate()) : null)
                        .endDate(latestExecution != null
                                ? toText(latestExecution.getEndDate()) : null)
                        .build());
            }
        }

        // =====================================================
        // 2. OBTENER PROCESOS DE IA FALLIDOS
        // =====================================================

        List<AIProcess> failedAIProcesses =
                aiProcessRepository.findByStatus("FAILED");

        for (AIProcess aiProcess : failedAIProcesses) {

            JobProcess job = aiProcess.getJob();
            MedicalDocument document = job.getMedicalDocument();

            errors.add(DocumentErrorResponse.builder()
                    .documentId(document.getId())
                    .originalName(document.getOriginalName())
                    .jobId(job.getId())
                    .stage("AI")
                    .modelName(aiProcess.getModelName())
                    .attemptCount(aiProcess.getAttemptCount())
                    .status(normalizeStatus(aiProcess.getStatus()))
                    .errorMessage(aiProcess.getErrorMessage())
                    .beginDate(toText(aiProcess.getBeginDate()))
                    .endDate(toText(aiProcess.getEndDate()))
                    .build());
        }

        return errors;
    }

    private Map<UUID, BigDecimal> getAverageConfidenceByJobIds(
            Collection<UUID> jobIds
    ) {

        if (jobIds == null || jobIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return fieldExtractedRepository
                .findAverageConfidenceByJobIds(jobIds)
                .stream()
                .collect(Collectors.toMap(
                        FieldExtractedRepository.JobConfidenceProjection::getJobId,
                        projection -> projection.getAverageConfidence()
                                .setScale(4, RoundingMode.HALF_UP)
                ));
    }


}