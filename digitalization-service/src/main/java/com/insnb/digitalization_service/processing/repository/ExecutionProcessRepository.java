package com.insnb.digitalization_service.processing.repository;

import com.insnb.digitalization_service.processing.entity.ExecutionProcess;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface ExecutionProcessRepository extends JpaRepository<ExecutionProcess, UUID> {

    List<ExecutionProcess> findByBatch_IdOrderByTryNumberDesc(UUID batchId);

    Optional<ExecutionProcess> findByRequestIdExtern(String requestIdExtern);

    Optional<ExecutionProcess> findTopByBatch_IdOrderByTryNumberDesc(UUID batchId);

    boolean existsByBatch_IdAndTryNumber(UUID batchId, Integer tryNumber);

    @EntityGraph(attributePaths = "batch")
    List<ExecutionProcess> findByBatch_IdIn(
            Collection<UUID> batchIds
    );

}
