package com.insnb.digitalization_service.document.service;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface IMedicalDocumentService<T> {

    public Optional<T> findById(UUID id);

    public Optional<T> findByStorageName(String storageName);

    public List<T> findByHashSha256(String hashSha256);

    public T save(T document);

    public void updateProcessPath(UUID documentId, String processPath);
}
