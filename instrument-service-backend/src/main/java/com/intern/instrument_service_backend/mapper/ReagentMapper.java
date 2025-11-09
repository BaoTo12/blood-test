package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.ReagentCreateDto;
import com.intern.instrument_service_backend.dto.ReagentResponseDto;
import com.intern.instrument_service_backend.entity.Reagent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ReagentMapper {

    ReagentMapper INSTANCE = Mappers.getMapper(ReagentMapper.class);

    Reagent toEntity(ReagentCreateDto dto);

    @Mapping(source = "instrument.id", target = "instrumentId")
    ReagentResponseDto toResponseDto(Reagent reagent);
}
