package com.intern.instrument_service_backend.dto.responses;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class RawResultResponseDto {
    private UUID id;
    private UUID instrumentId; // Assuming we'll map instrument.id to instrumentId
    private UUID runId;
    private UUID testOrderId;
    private String barcode;
    private String hl7Message;
    private Boolean sentToMonitoring;
    private Boolean sentToTestOrder;
    private LocalDateTime monitoringAckAt;
    private LocalDateTime testOrderAckAt;
    private Boolean canDelete;
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;
    private LocalDateTime deletedAt;
    private UUID deletedBy;
}
