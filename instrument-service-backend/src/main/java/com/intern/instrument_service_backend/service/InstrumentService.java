package com.intern.instrument_service_backend.service;

import com.intern.instrument_service_backend.dto.requests.InstrumentCreateDto;
import com.intern.instrument_service_backend.dto.responses.InstrumentResponseDto;
import com.intern.instrument_service_backend.dto.requests.InstrumentUpdateDto;
import com.intern.instrument_service_backend.dto.requests.InstrumentModeUpdateDto;

import java.util.List;
import java.util.UUID;

public interface InstrumentService {
    InstrumentResponseDto createInstrument(InstrumentCreateDto dto);

    InstrumentResponseDto getInstrumentById(UUID id);

    List<InstrumentResponseDto> getAllInstruments();

    InstrumentResponseDto updateInstrument(UUID id, InstrumentUpdateDto dto);

    InstrumentResponseDto changeInstrumentMode(UUID id, InstrumentModeUpdateDto dto);

    void deleteInstrument(UUID id);
}