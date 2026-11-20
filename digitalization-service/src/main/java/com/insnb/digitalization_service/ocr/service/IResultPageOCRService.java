package com.insnb.digitalization_service.ocr.service;

import java.util.UUID;
import java.util.List;

public interface IResultPageOCRService<T>{

    public List<T> findByExecution(UUID executionId);

    public boolean existsByExecutionAndPage(UUID executionId, Integer pageNumber);

    public T save(T result);

    public List<T> saveAll(List<T> results);

    public List<T> findByJobId(UUID jobId);

}
