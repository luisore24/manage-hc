package com.insnb.digitalization_service.processing.repository;

import com.insnb.digitalization_service.processing.entity.ReviewField;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;

public interface ReviewFieldRepository extends JpaRepository<ReviewField, UUID> {

    List<ReviewField> findByReviewDocument_IdOrderByCorrectionDateAsc(
            UUID reviewDocumentId
    );

    List<ReviewField> findByFieldExtracted_Id(UUID fieldExtractedId);

}
