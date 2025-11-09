package com.intern.instrument_service_backend.dto;

import com.intern.instrument_service_backend.entity.status.InstrumentStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class InstrumentResponseDto {
    private UUID id;
    private String name;
    private String model;
    private String serialNumber;
    private String location;
    private InstrumentStatus status;
    private String metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
