package com.insnb.digitalization_service.processing.repository;

import com.insnb.digitalization_service.processing.entity.BatchProcess;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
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

    boolean existsByJob_IdAndStatusIn(
            UUID jobId,
            Collection<String> statuses
    );

    @Modifying(
            flushAutomatically = true,
            clearAutomatically = true
    )
    @Query("""
    UPDATE BatchProcess b
    SET b.status = 'PROCESSING',
        b.beginDate = :beginDate
    WHERE b.id = :batchId
      AND b.status = 'PENDING'
""")
    int claimBatch(
            @Param("batchId") UUID batchId,
            @Param("beginDate") Instant beginDate
    );

    @EntityGraph(attributePaths = "job")
    List<BatchProcess> findByJob_IdIn(Collection<UUID> jobIds);

    @EntityGraph(attributePaths = {
            "job",
            "job.medicalDocument"
    })
    List<BatchProcess> findByStatus(String status);


}
