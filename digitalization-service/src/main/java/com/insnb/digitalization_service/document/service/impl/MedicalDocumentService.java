package com.insnb.digitalization_service.document.service.impl;

import com.insnb.digitalization_service.document.entity.MedicalDocument;
import com.insnb.digitalization_service.document.repository.MedicalDocumentRepository;
import com.insnb.digitalization_service.document.service.IMedicalDocumentService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class MedicalDocumentService implements IMedicalDocumentService<MedicalDocument> {

    private final MedicalDocumentRepository medicalDocumentRepository;
    private final EntityManager entityManager;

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
    @Transactional
    public boolean deleteCompletely(UUID id) {
        Optional<MedicalDocument> docOpt = medicalDocumentRepository.findById(id);
        if (docOpt.isEmpty()) {
            return false;
        }
        MedicalDocument doc = docOpt.get();
        String sourcePath = doc.getSourcePath();
        String processPath = doc.getProcessPath();

        // Eliminación en cascada ordenada según las llaves foráneas de insnb_digitalization
        String[] deleteStatements = {
                "DELETE FROM revision_campo WHERE revision_documental_id IN (SELECT id FROM revision_documental WHERE trabajo_id IN (SELECT id FROM trabajo_procesamiento WHERE documento_id = :docId)) OR campo_extraido_id IN (SELECT id FROM campo_extraido WHERE trabajo_id IN (SELECT id FROM trabajo_procesamiento WHERE documento_id = :docId))",
                "DELETE FROM revision_documental WHERE trabajo_id IN (SELECT id FROM trabajo_procesamiento WHERE documento_id = :docId)",
                "DELETE FROM campo_extraido WHERE trabajo_id IN (SELECT id FROM trabajo_procesamiento WHERE documento_id = :docId)",
                "DELETE FROM proceso_ia WHERE trabajo_id IN (SELECT id FROM trabajo_procesamiento WHERE documento_id = :docId)",
                "DELETE FROM incidencia_procesamiento WHERE trabajo_id IN (SELECT id FROM trabajo_procesamiento WHERE documento_id = :docId) OR lote_id IN (SELECT id FROM lote_procesamiento WHERE trabajo_id IN (SELECT id FROM trabajo_procesamiento WHERE documento_id = :docId)) OR ejecucion_id IN (SELECT id FROM ejecucion_procesamiento WHERE lote_id IN (SELECT id FROM lote_procesamiento WHERE trabajo_id IN (SELECT id FROM trabajo_procesamiento WHERE documento_id = :docId)))",
                "DELETE FROM resultado_pagina_ocr WHERE ejecucion_id IN (SELECT id FROM ejecucion_procesamiento WHERE lote_id IN (SELECT id FROM lote_procesamiento WHERE trabajo_id IN (SELECT id FROM trabajo_procesamiento WHERE documento_id = :docId)))",
                "DELETE FROM ejecucion_procesamiento WHERE lote_id IN (SELECT id FROM lote_procesamiento WHERE trabajo_id IN (SELECT id FROM trabajo_procesamiento WHERE documento_id = :docId))",
                "DELETE FROM lote_procesamiento WHERE trabajo_id IN (SELECT id FROM trabajo_procesamiento WHERE documento_id = :docId)",
                "DELETE FROM trabajo_procesamiento WHERE documento_id = :docId",
                "DELETE FROM documento_clinico WHERE id = :docId"
        };

        for (String sql : deleteStatements) {
            entityManager.createNativeQuery(sql)
                    .setParameter("docId", id)
                    .executeUpdate();
        }

        borrarArchivoSiExiste(sourcePath);
        borrarArchivoSiExiste(processPath);

        log.info("Documento eliminado completamente de Etapa 1 (BD + archivos). DocumentId: {}", id);
        return true;
    }

    private void borrarArchivoSiExiste(String pathStr) {
        if (pathStr == null || pathStr.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(Path.of(pathStr));
        } catch (Exception ex) {
            log.warn("No se pudo eliminar archivo físico {}: {}", pathStr, ex.getMessage());
        }
    }
}
