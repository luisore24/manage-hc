package com.insnb.digitalization_service.document.repository;

import com.insnb.digitalization_service.document.entity.MedicalDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Repository
public interface MedicalDocumentRepository extends JpaRepository<MedicalDocument, UUID> {

    Optional<MedicalDocument> findByStorageName(String storageName);

    boolean existsByStorageName(String storageName);

    List<MedicalDocument> findByHashSha256(String hashSha256);

}
