package com.intern.instrument_service_backend.dto.responses;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ReagentInstallationResponseDto {
    private UUID id;
    private UUID instrumentId;
    private UUID batchId;
    private ReagentStatus status;
    private Double installedQuantity;
    private Double currentQuantity;
    private String unit;
    private LocalDateTime installedAt;
    private LocalDateTime removedAt;
}
