package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.responses.ConfigurationResponseDto;
import com.intern.instrument_service_backend.entity.Configuration;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ConfigurationMapper {
    ConfigurationResponseDto toDto(Configuration configuration);
    List<ConfigurationResponseDto> toDtoList(List<Configuration> configurations);
}
