package com.intern.instrument_service_backend.dto.responses;

import com.intern.instrument_service_backend.entity.status.ReagentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ReagentHistoryResponseDto {
    private UUID id;
    private UUID reagentId;
    private ReagentStatus eventType;
    private ReagentStatus previousStatus;
    private ReagentStatus newStatus;
    private UUID receivedBy;
    private UUID operatorId;
    private Object metadata; // Use Object or a specific DTO if metadata structure is known
    private LocalDateTime createdAt;
}
