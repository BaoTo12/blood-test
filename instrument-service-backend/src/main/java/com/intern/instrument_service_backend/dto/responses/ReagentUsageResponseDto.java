package com.intern.instrument_service_backend.dto.responses;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ReagentUsageResponseDto {
    private UUID id;
    private UUID testRunId;
    private UUID instrumentId;
    private UUID installationId;
    private BigDecimal quantityUsed;
    private String unit;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}