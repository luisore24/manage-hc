package com.insnb.digitalization_service.processing.repository;

import com.insnb.digitalization_service.processing.entity.ReviewDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface ReviewDocumentRepository extends JpaRepository<ReviewDocument, UUID> {

    List<ReviewDocument> findByStatusOrderByCreationDateAsc(String status);

    Optional<ReviewDocument> findByJob_Id(UUID jobId);

    boolean existsByJob_Id(UUID jobId);

}
