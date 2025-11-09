package com.intern.instrument_service_backend.dto.responses;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ReagentBatchResponseDto {
    private UUID id;
    private UUID vendorSupplyId;
    private ReagentType reagentType;
    private String lotNumber;
    private LocalDate expiryDate;
    private Double totalQuantity;
    private Double remainingQuantity;
    private String unit;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
