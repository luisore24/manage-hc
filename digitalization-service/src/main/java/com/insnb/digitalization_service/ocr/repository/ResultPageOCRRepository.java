package com.insnb.digitalization_service.ocr.repository;

import com.insnb.digitalization_service.ocr.entity.ResultPageOCR;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;

public interface ResultPageOCRRepository extends JpaRepository<ResultPageOCR, UUID> {

    List<ResultPageOCR> findByExecution_IdOrderByPageNumberAsc(
            UUID executionId
    );

    boolean existsByExecution_IdAndPageNumber(
            UUID executionId,
            Integer pageNumber
    );

    List<ResultPageOCR> findByExecution_Batch_Job_IdOrderByPageNumberAsc(
            UUID jobId
    );

}
