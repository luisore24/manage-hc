package com.insnb.digitalization_service.ai.service.impl;

import com.insnb.digitalization_service.ai.entity.FieldExtracted;
import com.insnb.digitalization_service.ai.repository.FieldExtractedRepository;
import com.insnb.digitalization_service.ai.service.IFieldExtractedService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FieldExtractedServiceImpl implements IFieldExtractedService<FieldExtracted> {

    private final FieldExtractedRepository fieldExtractedRepository;

    @Override
    public List<FieldExtracted> findByJob(UUID jobId) {
        return fieldExtractedRepository.findByJob_IdOrderByPageNumberAsc(jobId);
    }

    @Override
    public List<FieldExtracted> findByJobAndFieldName(UUID jobId, String fieldName) {
        return fieldExtractedRepository.findByJob_IdAndFieldName(jobId, fieldName);
    }

    @Override
    public List<FieldExtracted> findByOcrPageResult(UUID resultPageOCRId) {
        return fieldExtractedRepository.findByResultPageOCR_Id(resultPageOCRId);
    }

    @Override
    @Transactional
    public FieldExtracted save(FieldExtracted field) {
        return fieldExtractedRepository.save(field);
    }

    @Override
    @Transactional
    public List<FieldExtracted> saveAll(List<FieldExtracted> fields) {
        return fieldExtractedRepository.saveAll(fields);
    }

    @Override
    @Transactional
    public List<FieldExtracted> replaceByJob(
            UUID jobId,
            List<FieldExtracted> fields
    ) {
        fieldExtractedRepository.deleteByJobId(jobId);

        return fieldExtractedRepository.saveAll(fields);
    }

}
