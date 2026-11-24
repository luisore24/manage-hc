package com.insnb.digitalization_service.processing.repository;

import com.insnb.digitalization_service.processing.entity.JobProcess;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.Collection;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface JobProcessRepository extends JpaRepository<JobProcess, UUID> {

    Page<JobProcess> findByStatus(String status, Pageable pageable);

    Page<JobProcess> findByStatusOrderByPriorityAscRequestDateAsc(
            String status,
            Pageable pageable
    );

    Page<JobProcess> findByMedicalDocument_IdOrderByRequestDateDesc(
            UUID documentId,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT j FROM JobProcess j WHERE j.id = :jobId")
    Optional<JobProcess> findByIdForUpdate(
            @Param("jobId") UUID jobId
    );

    @EntityGraph(attributePaths = "medicalDocument")
    List<JobProcess> findByMedicalDocument_IdInOrderByRequestDateDesc(
            Collection<UUID> documentIds
    );

    @EntityGraph(attributePaths = "medicalDocument")
    List<JobProcess> findByMedicalDocument_IdOrderByRequestDateDesc(
            UUID documentId
    );

    @EntityGraph(attributePaths = "medicalDocument")
    Optional<JobProcess> findWithMedicalDocumentById(UUID id);

}
