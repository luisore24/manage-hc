package com.insnb.digitalization_service.processing.service;
import com.insnb.digitalization_service.processing.entity.JobProcess;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IBatchProcessService<T> {

    List<T> findByJob(UUID jobId);

    List<T> findPendingByJob(UUID jobId);

    List<T> createBatches(JobProcess job);

    T save(T batch);

    Optional<T> findById(UUID id);

    boolean claimBatch(UUID batchId);

}
