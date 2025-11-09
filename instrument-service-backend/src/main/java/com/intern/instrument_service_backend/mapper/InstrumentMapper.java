package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.InstrumentCreateDto;
import com.intern.instrument_service_backend.dto.InstrumentResponseDto;
import com.intern.instrument_service_backend.dto.InstrumentUpdateDto;
import com.intern.instrument_service_backend.entity.Instrument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface InstrumentMapper {

    Instrument toEntity(InstrumentCreateDto dto);

    InstrumentResponseDto toDto(Instrument instrument);

    @Mapping(target = "id", ignore = true) // ID should not be updated
    @Mapping(target = "createdAt", ignore = true) // createdAt should not be updated
    @Mapping(target = "updatedAt", ignore = true) // updatedAt is handled by @UpdateTimestamp
    void updateEntityFromDto(InstrumentUpdateDto dto, @MappingTarget Instrument instrument);
}