package com.insnb.digitalization_service.processing.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IReviewDocumentService<T> {

    public Optional<T> findById(UUID id);

    public Optional<T> findByJob(UUID jobId);

    public List<T> findByStatus(String status);

    public boolean existsByJob(UUID jobId);

    public T createReview(T review);

    public T save(T review);

}
