package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;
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
    private UUID id;
    private UUID vendorSupplyId;
    private ReagentType reagentType;
    private String lotNumber;
    private LocalDate expiryDate;
    private BigDecimal totalQuantity;
    private BigDecimal remainingQuantity;
    private String unit;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
