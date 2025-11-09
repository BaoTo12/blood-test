package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class ReagentCreateDto {
    @NotNull(message = "Reagent type cannot be null")
    private ReagentType reagentType;

    @NotNull(message = "Lot number cannot be blank")
    private String lotNumber;

    @Future(message = "Expiry date must be in the future")
    @NotNull(message = "Expiry date cannot be null")
    private LocalDate expiryDate;

    @Positive(message = "Initial quantity must be positive")
    @NotNull(message = "Initial quantity cannot be null")
    private BigDecimal initialQuantity;

    @NotNull(message = "Unit cannot be blank")
    private String unit;

    @NotNull(message = "Vendor supply ID cannot be null")
    private UUID vendorSupplyId;
}