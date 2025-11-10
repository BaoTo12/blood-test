package com.intern.instrument_service_backend.service;

import com.intern.instrument_service_backend.dto.requests.ReagentBatchDto;
import com.intern.instrument_service_backend.dto.requests.ReagentInstallationCreateDto;
import com.intern.instrument_service_backend.dto.responses.ReagentInstallationResponseDto;
import com.intern.instrument_service_backend.dto.responses.VendorSupplyResponseDto;

import java.util.UUID;

public interface ReagentService {
    VendorSupplyResponseDto createReagentBatch(ReagentBatchDto reagentBatchDto);
    ReagentInstallationResponseDto installReagent(UUID instrumentId, ReagentInstallationCreateDto dto);

}
