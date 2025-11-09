package com.intern.instrument_service_backend.service;

import com.intern.instrument_service_backend.dto.requests.ReagentCreateDto;
import com.intern.instrument_service_backend.dto.requests.ReagentBatchCreateDto;
import com.intern.instrument_service_backend.dto.requests.ReagentInstallationCreateDto;
import com.intern.instrument_service_backend.dto.responses.ReagentBatchResponseDto;
import com.intern.instrument_service_backend.dto.responses.ReagentHistoryResponseDto;
import com.intern.instrument_service_backend.dto.responses.ReagentInstallationResponseDto;
import com.intern.instrument_service_backend.dto.requests.ReagentPatchDto;
import com.intern.instrument_service_backend.dto.responses.ReagentResponseDto;
import com.intern.instrument_service_backend.dto.requests.ReagentUseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ReagentService {
    ReagentBatchResponseDto createReagentBatch(UUID vendorSupplyId, ReagentBatchCreateDto dto);
    ReagentInstallationResponseDto installReagent(UUID instrumentId, ReagentInstallationCreateDto dto);
    ReagentResponseDto createReagent(UUID instrumentId, ReagentCreateDto dto);
    ReagentResponseDto updateReagent(UUID instrumentId, UUID reagentId, ReagentPatchDto dto);
    void removeReagent(UUID instrumentId, UUID reagentId);
    ReagentResponseDto useReagent(UUID instrumentId, UUID reagentId, ReagentUseDto dto);
    Page<ReagentResponseDto> getReagentsByInstrument(UUID instrumentId, Pageable pageable);
    ReagentResponseDto getReagentById(UUID instrumentId, UUID reagentId);
    Page<ReagentHistoryResponseDto> getReagentHistory(String vendor, LocalDateTime from, LocalDateTime to, Pageable pageable);
}
