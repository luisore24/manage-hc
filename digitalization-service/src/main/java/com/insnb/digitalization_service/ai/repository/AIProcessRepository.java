package com.insnb.digitalization_service.ai.repository;

import com.insnb.digitalization_service.ai.entity.AIProcess;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Optional;
import java.util.UUID;
import java.util.Collection;
import java.util.List;

public interface AIProcessRepository extends JpaRepository<AIProcess, UUID> {

    Optional<AIProcess> findByJob_Id(UUID jobId);

    boolean existsByJob_Id(UUID jobId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AIProcess a WHERE a.id = :processId")
    Optional<AIProcess> findByIdForUpdate(
            @Param("processId") UUID processId
    );

    @EntityGraph(attributePaths = {
            "job",
            "job.medicalDocument"
    })
    Optional<AIProcess> findWithJobAndDocumentById(UUID processId);

    @EntityGraph(attributePaths = "job")
    List<AIProcess> findByJob_IdIn(Collection<UUID> jobIds);


    @EntityGraph(attributePaths = {
            "job",
            "job.medicalDocument"
    })
    List<AIProcess> findByStatus(String status);

}