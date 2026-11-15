package com.insnb.digitalization_service.processing.service;

import java.util.UUID;
import java.util.List;

public interface IIncidentProcessService<T> {

    public List<T> findByJob(UUID jobId);
    public List<T> findUnsolved();
    public List<T> findRetryableUnsolved();
    public List<T> findByBatch(UUID batchId);
    public List<T> findByExecution(UUID executionId);
    public T registerIncident(T incident);
    public T save(T incident);
    public T resolveIncident(UUID incidentId, String resolutionDetail);

}
