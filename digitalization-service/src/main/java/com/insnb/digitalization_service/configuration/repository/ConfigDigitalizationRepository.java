package com.insnb.digitalization_service.configuration.repository;

import com.insnb.digitalization_service.configuration.entity.ConfigDigitalization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface ConfigDigitalizationRepository extends JpaRepository<ConfigDigitalization, UUID> {

    List<ConfigDigitalization> findByNameOrderByVersionDesc(String name);

    Optional<ConfigDigitalization> findByNameAndVersion(
            String name,
            Integer version
    );

    Optional<ConfigDigitalization> findByNameAndActiveTrue(String name);

    List<ConfigDigitalization> findByActiveTrue();

}
