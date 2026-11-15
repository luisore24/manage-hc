package com.insnb.digitalization_service.configuration.service;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface IConfigDigitalizationService<T> {

    public Optional<T> findById(UUID id);

    public List<T> findAll();

    public List<T> findByName(String name);

    public Optional<T> findByNameAndVersion(String name, Integer version);

    public Optional<T> findActiveByName(String name);

    public List<T> findAllActive();

    public T save(T configuration);

    public T createVersion(T configuration, UUID userId);

    public T activateConfiguration(UUID configurationId, UUID userId);

}
