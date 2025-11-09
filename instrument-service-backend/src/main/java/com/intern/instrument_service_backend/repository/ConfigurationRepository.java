package com.intern.instrument_service_backend.repository;

import com.intern.instrument_service_backend.entity.Configuration;
import com.intern.instrument_service_backend.entity.commonEnum.ConfigScope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConfigurationRepository extends JpaRepository<Configuration, String> { // Assuming 'key' is part of the composite primary key

    Optional<Configuration> findByKeyAndScopeAndInstrumentModel(String key, ConfigScope scope, String instrumentModel);

    Optional<Configuration> findByKeyAndScope(String key, ConfigScope scope);
}
