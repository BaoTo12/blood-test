package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.responses.RawResultResponseDto;
import com.intern.instrument_service_backend.entity.RawResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface RawResultMapper {
    @Mapping(source = "instrument.id", target = "instrumentId")
    @Mapping(source = "runId.id", target = "runId") // Assuming runId in RawResult is an entity
    RawResultResponseDto toDto(RawResult rawResult);
    List<RawResultResponseDto> toDtoList(List<RawResult> rawResults);
}
