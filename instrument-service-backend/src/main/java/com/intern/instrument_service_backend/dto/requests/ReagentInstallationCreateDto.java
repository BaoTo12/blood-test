package com.intern.instrument_service_backend.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.UUID;

@Data
public class ReagentInstallationCreateDto {
    @NotNull(message = "Reagent batch ID cannot be null")
    private UUID batchId;

    @NotNull(message = "Installed quantity cannot be null")
    @Positive(message = "Installed quantity must be positive")
    private Double installedQuantity;

    @NotNull(message = "Unit cannot be null")
    private String unit;

    @NotNull(message = "Operator ID cannot be null")
    private UUID operatorId;
}
