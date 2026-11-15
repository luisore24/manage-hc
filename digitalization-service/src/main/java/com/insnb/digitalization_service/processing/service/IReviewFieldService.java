package com.insnb.digitalization_service.processing.service;

import java.util.UUID;
import java.util.List;

public interface IReviewFieldService<T> {

    public List<T> findByReviewDocument(UUID reviewDocumentId);

    public List<T> findByExtractedField(UUID fieldExtractedId);

    public T save(T reviewField);

    public List<T> saveAll(List<T> reviewFields);

}
