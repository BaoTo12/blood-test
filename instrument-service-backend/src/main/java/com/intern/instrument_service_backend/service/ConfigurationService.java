package com.intern.instrument_service_backend.service;

import com.intern.instrument_service_backend.dto.requests.ConfigurationCreateDto;
import com.intern.instrument_service_backend.dto.requests.ConfigurationUpdateDto;
import com.intern.instrument_service_backend.dto.responses.ConfigurationResponseDto;
import com.intern.instrument_service_backend.entity.commonEnum.ConfigScope;

import java.util.List;
import java.util.UUID;

public interface ConfigurationService {
    ConfigurationResponseDto createConfiguration(ConfigurationCreateDto dto);
    ConfigurationResponseDto getConfiguration(String key, ConfigScope scope, String instrumentModel);
    List<ConfigurationResponseDto> getAllConfigurations();
    ConfigurationResponseDto updateConfiguration(String key, ConfigScope scope, String instrumentModel, ConfigurationUpdateDto dto);
    void deleteConfiguration(String key, ConfigScope scope, String instrumentModel);
}
