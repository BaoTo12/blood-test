package com.intern.instrument_service_backend.dto.responses;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ReagentUsageResponseDto {
    private UUID id;
    private UUID runId;
    private UUID instrumentId; // Assuming we'll map instrument.id to instrumentId
    private UUID reagentId; // Assuming we'll map reagent.id to reagentId
    private String testOrderId;
    private String barcode;
    private BigDecimal quantityUsed;
    private String unit;
    private LocalDateTime usedAt;
}
