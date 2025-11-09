package com.intern.instrument_service_backend.dto.responses;

import com.intern.instrument_service_backend.entity.status.RunStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class TestRunResponseDto {
    private UUID id;
    private String runId;
    private UUID instrumentId; // Assuming we'll map instrument.id to instrumentId
    private UUID operatorId;
    private Integer totalSamples;
    private RunStatus status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
