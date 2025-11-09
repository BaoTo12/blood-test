package com.intern.instrument_service_backend.dto.responses;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentStatus;
import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ReagentResponseDto {
    private UUID id;
    private UUID instrumentId;
    private ReagentType reagentType;
    private String lotNumber;
    private LocalDate expiryDate;
    private ReagentStatus status;
    private BigDecimal initialQuantity;
    private BigDecimal currentQuantity;
    private String unit;
    private UUID vendorSupplyId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}