package com.insnb.digitalization_service.processing.repository;

import com.insnb.digitalization_service.processing.entity.IncidentProcess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;

public interface IncidentProcessRepository extends JpaRepository<IncidentProcess, UUID> {

    List<IncidentProcess> findByJobProcess_IdOrderByOcurrenceDateDesc(
            UUID jobId
    );

    List<IncidentProcess> findBySolvedFalseOrderByOcurrenceDateDesc();

    List<IncidentProcess> findByRetryableTrueAndSolvedFalse();

    List<IncidentProcess> findByBatchProcess_Id(UUID batchId);

    List<IncidentProcess> findByExecutionProcess_Id(UUID executionId);

}
