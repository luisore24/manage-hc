package com.insnb.digitalization_service.document.service.impl;

import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.document.repository.MedicalDocumentRepository;
import com.insnb.digitalization_service.document.service.IMedicalDocumentService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MedicalDocumentService implements IMedicalDocumentService<MedicalDocument> {


    private final MedicalDocumentRepository medicalDocumentRepository;


    @Override
    public Optional<MedicalDocument> findById(UUID id) {
        return medicalDocumentRepository.findById(id);
    }

    @Override
    public Optional<MedicalDocument> findByStorageName(String storageName) {
        return medicalDocumentRepository.findByStorageName(storageName);
    }

    @Override
    public List<MedicalDocument> findByHashSha256(String hashSha256) {
        return medicalDocumentRepository.findByHashSha256(hashSha256);
    }

    @Override
    @Transactional
    public MedicalDocument save(MedicalDocument document) {
        return medicalDocumentRepository.save(document);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateProcessPath(UUID documentId, String processPath) {
        MedicalDocument document = medicalDocumentRepository.findById(documentId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Medical document not found: " + documentId
                ));

        document.setProcessPath(processPath);
        medicalDocumentRepository.save(document);
    }
}
