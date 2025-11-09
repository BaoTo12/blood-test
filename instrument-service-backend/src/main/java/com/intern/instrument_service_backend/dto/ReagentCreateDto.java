package com.intern.instrument_service_backend.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReagentCreateDto(
        @NotBlank String reagentType,
        @NotBlank String lotNumber,
        @Future LocalDate expiryDate,
        @Positive BigDecimal quantity,
        @NotBlank String unit,
        @NotNull String vendorName,
        @NotNull String vendorId
) {
}
