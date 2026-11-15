package com.insnb.digitalization_service.processing.repository;

import com.insnb.digitalization_service.processing.entity.JobProcess;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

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

}
