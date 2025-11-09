package com.intern.instrument_service_backend.service;

import com.intern.instrument_service_backend.dto.ReagentCreateDto;
import com.intern.instrument_service_backend.dto.ReagentResponseDto;

import java.util.List;
import java.util.UUID;

public interface ReagentService {
    ReagentResponseDto createReagent(UUID instrumentId, ReagentCreateDto reagentCreateDto);
    List<ReagentResponseDto> getAllReagentsByInstrumentId(UUID instrumentId);
    ReagentResponseDto getReagentById(UUID reagentId);
    void deleteReagent(UUID reagentId);
}