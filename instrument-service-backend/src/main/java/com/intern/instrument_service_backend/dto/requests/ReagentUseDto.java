package com.intern.instrument_service_backend.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class ReagentUseDto {
    @Positive(message = "Quantity used must be positive")
    @NotNull(message = "Quantity used cannot be null")
    private BigDecimal quantityUsed;

    @NotNull(message = "Run ID cannot be null")
    private String runId; // Changed to String based on V1__init_schema.sql

    private String testOrderId; // Optional
    private String barcode; // Optional
    private UUID operatorId; // Optional
}
