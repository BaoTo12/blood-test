package com.intern.instrument_service_backend.dto.responses;

import com.intern.instrument_service_backend.entity.status.InstrumentStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class InstrumentEventResponseDto {
    private UUID id;
    private UUID instrumentId; // Assuming we'll map instrument.id to instrumentId
    private String eventType;
    private InstrumentStatus previousStatus;
    private InstrumentStatus newStatus;
    private String reason;
    private Boolean qcPassed;
    private String payload;
    private UUID actor;
    private LocalDateTime createdAt;
}
