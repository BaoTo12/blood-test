package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.responses.ReagentUsageResponseDto;
import com.intern.instrument_service_backend.entity.ReagentUsage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ReagentUsageMapper {
    @Mapping(source = "runId.id", target = "runId")
    @Mapping(source = "instrument.id", target = "instrumentId")
    @Mapping(source = "reagent.id", target = "reagentId")
    ReagentUsageResponseDto toDto(ReagentUsage reagentUsage);
    List<ReagentUsageResponseDto> toDtoList(List<ReagentUsage> reagentUsages);
}
