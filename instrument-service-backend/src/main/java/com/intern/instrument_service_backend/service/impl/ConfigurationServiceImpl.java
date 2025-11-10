package com.intern.instrument_service_backend.service.impl;

import com.intern.instrument_service_backend.dto.requests.ConfigurationCreateDto;
import com.intern.instrument_service_backend.dto.requests.ConfigurationUpdateDto;
import com.intern.instrument_service_backend.dto.responses.ConfigurationResponseDto;
import com.intern.instrument_service_backend.entity.Configuration;
import com.intern.instrument_service_backend.entity.commonEnum.ConfigScope;
import com.intern.instrument_service_backend.exception.AppException;
import com.intern.instrument_service_backend.exception.ErrorCode;
import com.intern.instrument_service_backend.mapper.ConfigurationMapper;
import com.intern.instrument_service_backend.repository.ConfigurationRepository;
import com.intern.instrument_service_backend.service.ConfigurationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConfigurationServiceImpl implements ConfigurationService {

    private final ConfigurationRepository configurationRepository;
    private final ConfigurationMapper configurationMapper;

    @Override
    @Transactional
    public ConfigurationResponseDto createConfiguration(ConfigurationCreateDto dto) {
//        // Validate if SPECIFIC scope has instrumentModel
//        if (dto.getScope() == ConfigScope.SPECIFIC && (dto.getInstrumentModel() == null || dto.getInstrumentModel().isBlank())) {
//            throw new AppException(ErrorCode.VALIDATION_ERROR, "Instrument model is required for SPECIFIC configurations.");
//        }
//        // Validate if GENERAL scope does not have instrumentModel
//        if (dto.getScope() == ConfigScope.GENERAL && dto.getInstrumentModel() != null && !dto.getInstrumentModel().isBlank()) {
//            throw new AppException(ErrorCode.VALIDATION_ERROR, "Instrument model should not be provided for GENERAL configurations.");
//        }
//
//        // Check for uniqueness (key, scope, instrumentModel)
//        Optional<Configuration> existingConfig = configurationRepository.findByKeyAndScopeAndInstrumentModel(dto.getKey(), dto.getScope(), dto.getInstrumentModel());
//        if (existingConfig.isPresent()) {
//            throw new AppException(ErrorCode.DUPLICATE_CONFIGURATION, "Configuration with key '" + dto.getKey() + "', scope '" + dto.getScope() + "' and instrument model '" + dto.getInstrumentModel() + "' already exists.");
//        }
//
//        Configuration configuration = configurationMapper.toEntity(dto);
//        configuration.setCreatedAt(LocalDateTime.now());
//        configuration.setUpdatedAt(LocalDateTime.now());
//        configuration.setVersion(1L);
//        configuration.setIsActive(true); // Default to active
//        configuration = configurationRepository.save(configuration);
//        return configurationMapper.toDto(configuration);
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ConfigurationResponseDto getConfiguration(String key, ConfigScope scope, String instrumentModel) {
        // Strategy: first look for SPECIFIC, then fallback to GENERAL
        Optional<Configuration> config = Optional.empty();

        if (instrumentModel != null && !instrumentModel.isBlank()) {
            config = configurationRepository.findByKeyAndScopeAndInstrumentModel(key, ConfigScope.SPECIFIC, instrumentModel);
        }

        if (config.isEmpty()) {
            config = configurationRepository.findByKeyAndScope(key, ConfigScope.GENERAL);
        }

        return config.map(configurationMapper::toDto)
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Configuration not found for key: " + key + ", scope: " + scope + ", model: " + instrumentModel));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConfigurationResponseDto> getAllConfigurations() {
        return configurationRepository.findAll().stream()
                .map(configurationMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public ConfigurationResponseDto updateConfiguration(String key, ConfigScope scope, String instrumentModel, ConfigurationUpdateDto dto) {
//        Configuration configuration = configurationRepository.findByKeyAndScopeAndInstrumentModel(key, scope, instrumentModel)
//                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Configuration not found for key: " + key + ", scope: " + scope + ", model: " + instrumentModel));
//
//        configurationMapper.updateEntityFromDto(dto, configuration);
//        configuration.setUpdatedAt(LocalDateTime.now());
//        configuration.setVersion(configuration.getVersion() + 1);
//        configuration = configurationRepository.save(configuration);
//        return configurationMapper.toDto(configuration);
        return null;
    }

    @Override
    @Transactional
    public void deleteConfiguration(String key, ConfigScope scope, String instrumentModel) {
        Configuration configuration = configurationRepository.findByKeyAndScopeAndInstrumentModel(key, scope, instrumentModel)
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Configuration not found for key: " + key + ", scope: " + scope + ", model: " + instrumentModel));
        configurationRepository.delete(configuration);
    }
}
