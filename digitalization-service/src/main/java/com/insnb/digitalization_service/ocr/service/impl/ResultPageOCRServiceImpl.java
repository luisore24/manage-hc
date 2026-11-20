package com.insnb.digitalization_service.ocr.service.impl;

import com.insnb.digitalization_service.ocr.entity.ResultPageOCR;
import com.insnb.digitalization_service.ocr.repository.ResultPageOCRRepository;
import com.insnb.digitalization_service.ocr.service.IResultPageOCRService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ResultPageOCRServiceImpl implements IResultPageOCRService<ResultPageOCR> {

    private final ResultPageOCRRepository resultPageOCRRepository;

    @Override
    public List<ResultPageOCR> findByExecution(UUID executionId) {
        return resultPageOCRRepository.findByExecution_IdOrderByPageNumberAsc(executionId);
    }

    @Override
    public boolean existsByExecutionAndPage(UUID executionId, Integer pageNumber) {
        return resultPageOCRRepository.existsByExecution_IdAndPageNumber(executionId, pageNumber);
    }

    @Override
    public ResultPageOCR save(ResultPageOCR result) {
        return resultPageOCRRepository.save(result);
    }

    @Override
    @Transactional
    public List<ResultPageOCR> saveAll(List<ResultPageOCR> results) {
        return resultPageOCRRepository.saveAll(results);
    }

    @Override
    public List<ResultPageOCR> findByJobId(UUID jobId) {
        return resultPageOCRRepository
                .findByExecution_Batch_Job_IdOrderByPageNumberAsc(jobId);
    }

}
