package com.insnb.digitalization_service.processing.service.impl;

import com.insnb.digitalization_service.processing.entity.BatchProcess;
import com.insnb.digitalization_service.processing.entity.ExecutionProcess;
import com.insnb.digitalization_service.processing.repository.ExecutionProcessRepository;
import com.insnb.digitalization_service.processing.service.IExecutionProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExecutionProcessServiceImpl implements IExecutionProcessService<ExecutionProcess> {

    private final ExecutionProcessRepository executionProcessRepository;

    @Override
    public Optional<ExecutionProcess> findById(UUID id) {
        return executionProcessRepository.findById(id);
    }

    @Override
    public List<ExecutionProcess> findByBatch(UUID batchId) {
        return executionProcessRepository.findByBatch_IdOrderByTryNumberDesc(batchId);
    }

    @Override
    public Optional<ExecutionProcess> findByRequestId(String requestId) {
        return executionProcessRepository.findByRequestIdExtern(requestId);
    }

    @Override
    public Optional<ExecutionProcess> findLatestByBatch(UUID batchId) {
        return executionProcessRepository.findTopByBatch_IdOrderByTryNumberDesc(batchId);
    }

    @Override
    @Transactional
    public ExecutionProcess createExecution(BatchProcess batch, String requestId) {

        if (batch == null || batch.getId() == null) {
            throw new IllegalArgumentException(
                    "El lote debe estar persistido."
            );
        }

        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException(
                    "El identificador externo es obligatorio."
            );
        }

        Optional<ExecutionProcess> latestExecution =
                findLatestByBatch(batch.getId());

        int nextTryNumber = latestExecution
                .map(execution -> execution.getTryNumber() + 1)
                .orElse(1);

        ExecutionProcess execution = new ExecutionProcess();

        execution.setBatch(batch);
        execution.setTryNumber(nextTryNumber);
        execution.setRequestIdExtern(requestId);
        execution.setStatus("PENDING");

        return executionProcessRepository.save(execution);
    }

    @Override
    @Transactional
    public ExecutionProcess startExecution(UUID executionId, String workerId) {

        if (workerId == null || workerId.isBlank()) {
            throw new IllegalArgumentException(
                    "El identificador del worker es obligatorio"
            );
        }

        ExecutionProcess execution = executionProcessRepository
                .findById(executionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Execution not found: " + executionId
                ));

        if (!"PENDING".equals(execution.getStatus())) {
            throw new IllegalStateException(
                    "Only pending executions can be started"
            );
        }

        execution.setStatus("PROCESSING");
        execution.setWorkerId(workerId);
        execution.setBeginDate(Instant.now());

        return executionProcessRepository.save(execution);
    }

    @Override
    @Transactional
    public ExecutionProcess completeExecution(UUID executionId) {
        ExecutionProcess execution = executionProcessRepository
                .findById(executionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Execution not found: " + executionId
                ));

        if (!"PROCESSING".equals(execution.getStatus())) {
            throw new IllegalStateException(
                    "Only processing executions can be completed"
            );
        }

        Instant endDate = Instant.now();

        execution.setStatus("COMPLETED");
        execution.setEndDate(endDate);

        if (execution.getBeginDate() != null) {
            execution.setDurationMs(
                    endDate.toEpochMilli()
                            - execution.getBeginDate().toEpochMilli()
            );
        }

        return executionProcessRepository.save(execution);
    }

    @Override
    @Transactional
    public ExecutionProcess failExecution(
            UUID executionId,
            String errorMessage
    ) {

        ExecutionProcess execution = executionProcessRepository
                .findById(executionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Execution not found: " + executionId
                ));

        if (!"PENDING".equals(execution.getStatus())
                && !"PROCESSING".equals(execution.getStatus())) {

            throw new IllegalStateException(
                    "Only pending or processing executions can be failed"
            );
        }

        Instant endDate = Instant.now();

        execution.setStatus("FAILED");
        execution.setEndDate(endDate);
        execution.setErrorMessage(
                errorMessage != null && !errorMessage.isBlank()
                        ? errorMessage
                        : "Error desconocido durante la ejecución"
        );

        if (execution.getBeginDate() != null) {

            execution.setDurationMs(
                    endDate.toEpochMilli()
                            - execution.getBeginDate().toEpochMilli()
            );
        }

        return executionProcessRepository.save(execution);
    }
}
