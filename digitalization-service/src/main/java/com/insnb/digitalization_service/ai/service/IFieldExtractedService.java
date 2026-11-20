package com.insnb.digitalization_service.ai.service;

import java.util.UUID;
import java.util.List;

public interface IFieldExtractedService<T> {

    public List<T> findByJob(UUID jobId);

    public List<T> findByJobAndFieldName(UUID jobId, String fieldName);

    public List<T> findByOcrPageResult(UUID resultPageOCRId);

    public T save(T field);

    public List<T> saveAll(List<T> fields);

    public List<T> replaceByJob(UUID jobId, List<T> fields);

}
