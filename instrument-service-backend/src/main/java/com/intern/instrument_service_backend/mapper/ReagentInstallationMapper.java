package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.requests.ReagentInstallationCreateDto;
import com.intern.instrument_service_backend.dto.responses.ReagentInstallationResponseDto;
import com.intern.instrument_service_backend.entity.ReagentInstallation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ReagentInstallationMapper {
    @Mapping(target = "reagentBatch", ignore = true)
    @Mapping(target = "instrument", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "currentQuantity", ignore = true)
    @Mapping(target = "installedAt", ignore = true)
    @Mapping(target = "removedAt", ignore = true)
    ReagentInstallation toEntity(ReagentInstallationCreateDto dto);


    ReagentInstallationResponseDto toDto(ReagentInstallation entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "instrument", ignore = true)
    @Mapping(target = "reagentBatch", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "installedQuantity", ignore = true)
    @Mapping(target = "currentQuantity", ignore = true)
    @Mapping(target = "unit", ignore = true)
    @Mapping(target = "installedAt", ignore = true)
    @Mapping(target = "removedAt", ignore = true)
    void updateEntityFromDto(ReagentInstallationCreateDto dto, @MappingTarget ReagentInstallation entity);
}
