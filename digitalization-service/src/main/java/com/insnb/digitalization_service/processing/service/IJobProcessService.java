package com.insnb.digitalization_service.processing.service;

import com.insnb.digitalization_service.processing.entity.JobProcess;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface IJobProcessService<T> {

    public Optional<T> findById(UUID id);

    public Page<T> findByStatus(String status, Pageable pageable);

    public Page<T> findPendingJobs(Pageable pageable);

    public Page<T> findByDocument(UUID documentId, Pageable pageable);

    public T save(T jobProcess);

    public void finalizeOCRJob(UUID jobId);

    public Optional<JobProcess> findWithMedicalDocumentById(UUID id);

}
