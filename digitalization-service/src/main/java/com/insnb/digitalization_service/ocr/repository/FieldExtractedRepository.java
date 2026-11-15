package com.insnb.digitalization_service.ocr.repository;

import com.insnb.digitalization_service.ocr.entity.FieldExtracted;
import org.springframework.data.jpa.repository.JpaRepository;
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

}
