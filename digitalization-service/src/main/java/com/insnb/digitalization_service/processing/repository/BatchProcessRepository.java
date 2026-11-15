package com.insnb.digitalization_service.processing.repository;

import com.insnb.digitalization_service.processing.entity.BatchProcess;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface BatchProcessRepository extends JpaRepository<BatchProcess, UUID> {

    List<BatchProcess> findByJob_IdOrderByNumberBactchAsc(UUID jobId);

    List<BatchProcess> findByJob_IdAndStatus(
            UUID jobId,
            String status
    );

    boolean existsByJob_IdAndNumberBactch(
            UUID jobId,
            Integer numberBactch
    );

    @Override
    @EntityGraph(attributePaths = {
            "job",
            "job.medicalDocument"
    })
    Optional<BatchProcess> findById(UUID id);

}
