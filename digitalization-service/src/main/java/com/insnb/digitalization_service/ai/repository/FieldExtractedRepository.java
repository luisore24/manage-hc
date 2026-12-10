package com.insnb.digitalization_service.ai.repository;

import com.insnb.digitalization_service.ai.entity.FieldExtracted;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;

@Repository
public interface FieldExtractedRepository extends JpaRepository<FieldExtracted, UUID> {

    List<FieldExtracted> findByJob_IdOrderByPageNumberAsc(UUID jobId);

    List<FieldExtracted> findByJob_IdAndFieldName(
            UUID jobId,
            String fieldName
    );

    List<FieldExtracted> findByResultPageOCR_Id(UUID resultPageOCRId);

    @Modifying
    @Query("""
        DELETE FROM FieldExtracted f
        WHERE f.job.id = :jobId
        """)
    int deleteByJobId(@Param("jobId") UUID jobId);

}
