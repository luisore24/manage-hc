package com.insnb.digitalization_service.processing.service;

import com.insnb.digitalization_service.processing.entity.BatchProcess;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IExecutionProcessService<T> {

    public Optional<T> findById(UUID id);

    public List<T> findByBatch(UUID batchId);

    public Optional<T> findByRequestId(String requestId);

    public Optional<T> findLatestByBatch(UUID batchId);

    public T createExecution(BatchProcess batch, String requestId);

    public T startExecution(UUID executionId, String workerId);

    public T completeExecution(UUID executionId);

    public T failExecution(UUID executionId, String errorMessage);

}
