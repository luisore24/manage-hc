package com.insnb.digitalization_service.processing.service.impl;

import com.insnb.digitalization_service.processing.entity.ReviewField;
import com.insnb.digitalization_service.processing.repository.ReviewFieldRepository;
import com.insnb.digitalization_service.processing.service.IReviewFieldService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewFieldService implements IReviewFieldService<ReviewField> {

    private final ReviewFieldRepository reviewFieldRepository;

    @Override
    public List<ReviewField> findByReviewDocument(UUID reviewDocumentId) {
        return reviewFieldRepository.findByReviewDocument_IdOrderByCorrectionDateAsc(reviewDocumentId);
    }

    @Override
    public List<ReviewField> findByExtractedField(UUID fieldExtractedId) {
        return reviewFieldRepository.findByFieldExtracted_Id(fieldExtractedId);
    }

    @Override
    @Transactional
    public ReviewField save(ReviewField reviewField) {
        return reviewFieldRepository.save(reviewField);
    }

    @Override
    @Transactional
    public List<ReviewField> saveAll(List<ReviewField> reviewFields) {
        return reviewFieldRepository.saveAll(reviewFields);
    }
}
