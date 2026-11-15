package com.insnb.digitalization_service.processing.service.impl;

import com.insnb.digitalization_service.processing.entity.ReviewDocument;
import com.insnb.digitalization_service.processing.repository.ReviewDocumentRepository;
import com.insnb.digitalization_service.processing.service.IReviewDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewDocumentServiceImpl implements IReviewDocumentService<ReviewDocument> {

    private final ReviewDocumentRepository reviewDocumentRepository;

    @Override
    public Optional<ReviewDocument> findById(UUID id) {
        return reviewDocumentRepository.findById(id);
    }

    @Override
    public Optional<ReviewDocument> findByJob(UUID jobId) {
        return reviewDocumentRepository.findByJob_Id(jobId);
    }

    @Override
    public List<ReviewDocument> findByStatus(String status) {
        return reviewDocumentRepository.findByStatusOrderByCreationDateAsc(status);
    }

    @Override
    public boolean existsByJob(UUID jobId) {
        return reviewDocumentRepository.existsByJob_Id(jobId);
    }

    @Override
    @Transactional
    public ReviewDocument createReview(ReviewDocument review) {

        UUID jobId = review.getJob().getId();

        if (reviewDocumentRepository.existsByJob_Id(jobId)) {
            throw new IllegalStateException(
                    "Ya existe una revisión documental para esta solicitud."
            );
        }

        review.setCreationDate(Instant.now());

        return reviewDocumentRepository.save(review);

    }

    @Override
    @Transactional
    public ReviewDocument save(ReviewDocument review) {
        return reviewDocumentRepository.save(review);
    }
}
