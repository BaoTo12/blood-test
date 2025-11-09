package com.intern.instrument_service_backend.service;

import com.intern.instrument_service_backend.dto.InstrumentCreateDto;
import com.intern.instrument_service_backend.dto.InstrumentResponseDto;
import com.intern.instrument_service_backend.dto.InstrumentUpdateDto;

import java.util.List;
import java.util.UUID;

public interface InstrumentService {
    InstrumentResponseDto createInstrument(InstrumentCreateDto dto);

    InstrumentResponseDto getInstrumentById(UUID id);

    List<InstrumentResponseDto> getAllInstruments();

    InstrumentResponseDto updateInstrument(UUID id, InstrumentUpdateDto dto);

    void deleteInstrument(UUID id);
}