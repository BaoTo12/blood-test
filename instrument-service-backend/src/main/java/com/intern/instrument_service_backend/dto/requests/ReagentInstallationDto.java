package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReagentInstallationDto {
    private UUID id;
    private UUID instrumentId;
    private UUID reagentBatchId;
    private ReagentStatus status;
    private BigDecimal installedQuantity;
    private BigDecimal currentQuantity;
    private String unit;
    private LocalDateTime installedAt;
    private LocalDateTime removedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
