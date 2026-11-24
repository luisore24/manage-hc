package com.insnb.digitalization_service.ai.repository;

import com.insnb.digitalization_service.ai.entity.FieldExtracted;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Collection;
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

    interface JobConfidenceProjection {
        UUID getJobId();
        BigDecimal getAverageConfidence();
    }

    @Query(value = """
    SELECT
        trabajo_id AS "jobId",
        AVG(COALESCE(confianza, 0)) AS "averageConfidence"
    FROM campo_extraido
    WHERE trabajo_id IN (:jobIds)
    GROUP BY trabajo_id
    """, nativeQuery = true)
    List<JobConfidenceProjection> findAverageConfidenceByJobIds(
            @Param("jobIds") Collection<UUID> jobIds
    );
}