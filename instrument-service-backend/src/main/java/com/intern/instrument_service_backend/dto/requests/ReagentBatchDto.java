package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReagentBatchDto {
    @NotNull(message = "Vendor Supply cannot be null")
    private UUID vendorId;

    @NotNull(message = "Reagent type cannot be null")
    private ReagentType reagentType;

    @NotNull(message = "Expiry date cannot be null")
    @Future
    private LocalDate expiryDate;

    @NotNull(message = "Total quantity cannot be null")
    @Positive(message = "Total quantity must be positive")
    private BigDecimal totalQuantity;

    @NotBlank(message = "Unit cannot be blank")
    private String unit;

    @Future
    private LocalDate orderDate;
    @Future
    private LocalDate receiptDate;
    @NotNull
    private String storageLocation;
    private String notes;
}
