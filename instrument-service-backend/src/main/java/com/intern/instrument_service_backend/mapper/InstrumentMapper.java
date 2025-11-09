package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.InstrumentResponseDto;
import com.intern.instrument_service_backend.entity.Instrument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface InstrumentMapper {
    InstrumentResponseDto toDto(Instrument instrument);
    List<InstrumentResponseDto> toDtoList(List<Instrument> instruments);
}
