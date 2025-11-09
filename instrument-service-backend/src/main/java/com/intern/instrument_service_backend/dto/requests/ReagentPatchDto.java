package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentStatus;
import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class ReagentPatchDto {
    private ReagentType reagentType;
    private String lotNumber;
    @Future(message = "Expiry date must be in the future")
    private LocalDate expiryDate;
    private ReagentStatus status;
    @PositiveOrZero(message = "Current quantity must be positive or zero")
    private BigDecimal currentQuantity;
    private String unit;
    private UUID vendorSupplyId;
}
