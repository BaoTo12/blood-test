package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.responses.InstrumentEventResponseDto;
import com.intern.instrument_service_backend.entity.InstrumentEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface InstrumentEventMapper {
    @Mapping(source = "instrument.id", target = "instrumentId")
    InstrumentEventResponseDto toDto(InstrumentEvent instrumentEvent);
    List<InstrumentEventResponseDto> toDtoList(List<InstrumentEvent> instrumentEvents);


}
