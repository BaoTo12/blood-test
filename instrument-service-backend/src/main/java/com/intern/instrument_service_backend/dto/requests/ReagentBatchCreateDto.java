package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class ReagentBatchCreateDto {
    @NotNull(message = "Reagent type cannot be null")
    private ReagentType reagentType;

    @NotBlank(message = "Lot number cannot be blank")
    private String lotNumber;

    @NotNull(message = "Expiry date cannot be null")
    private LocalDate expiryDate;

    @NotNull(message = "Total quantity cannot be null")
    @Positive(message = "Total quantity must be positive")
    private Double totalQuantity;

    @NotBlank(message = "Unit cannot be blank")
    private String unit;
}
