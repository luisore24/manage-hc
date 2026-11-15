package com.insnb.digitalization_service.configuration.service.impl;

import com.insnb.digitalization_service.configuration.entity.ConfigDigitalization;
import com.insnb.digitalization_service.configuration.repository.ConfigDigitalizationRepository;
import com.insnb.digitalization_service.configuration.service.IConfigDigitalizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ConfigDigitalizationServiceImpl implements IConfigDigitalizationService<ConfigDigitalization> {

    private final ConfigDigitalizationRepository configDigitalizationRepository;

    @Override
    public Optional<ConfigDigitalization> findById(UUID id) {
        return configDigitalizationRepository.findById(id);
    }

    @Override
    public List<ConfigDigitalization> findAll() {
        return configDigitalizationRepository.findAll();
    }

    @Override
    public List<ConfigDigitalization> findByName(String name) {
        return configDigitalizationRepository.findByNameOrderByVersionDesc(name);
    }

    @Override
    public Optional<ConfigDigitalization> findByNameAndVersion(String name, Integer version) {
        return configDigitalizationRepository.findByNameAndVersion(name, version);
    }

    @Override
    public Optional<ConfigDigitalization> findActiveByName(String name) {
        return configDigitalizationRepository.findByNameAndActiveTrue(name);
    }

    @Override
    public List<ConfigDigitalization> findAllActive() {
        return configDigitalizationRepository.findByActiveTrue();
    }

    @Override
    @Transactional
    public ConfigDigitalization save(ConfigDigitalization configuration) {
        return configDigitalizationRepository.save(configuration);
    }

    @Override
    @Transactional
    public ConfigDigitalization createVersion(ConfigDigitalization configuration, UUID userId) {

        List<ConfigDigitalization> versions =
                configDigitalizationRepository.findByNameOrderByVersionDesc(
                        configuration.getName()
                );

        int nextVersion = versions.isEmpty()
                ? 1
                : versions.get(0).getVersion() + 1;

        configuration.setId(null);
        configuration.setVersion(nextVersion);
        configuration.setActive(false);
        configuration.setCreationDate(Instant.now());
        configuration.setUpdateDate(null);
        configuration.setUpdateUser(userId);

        return configDigitalizationRepository.save(configuration);
    }

    @Override
    @Transactional
    public ConfigDigitalization activateConfiguration(UUID configurationId, UUID userId) {

        ConfigDigitalization configuration = configDigitalizationRepository
                .findById(configurationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la configuración: " + configurationId
                ));

        List<ConfigDigitalization> versions =
                configDigitalizationRepository.findByNameOrderByVersionDesc(
                        configuration.getName()
                );

        for (ConfigDigitalization version : versions) {
            if (Boolean.TRUE.equals(version.getActive())) {
                version.setActive(false);
                version.setUpdateUser(userId);
            }
        }

        configuration.setActive(true);
        configuration.setUpdateUser(userId);

        configDigitalizationRepository.saveAll(versions);

        return configDigitalizationRepository.save(configuration);
    }
}
