package com.intern.instrument_service_backend.dto.events;

import com.intern.instrument_service_backend.entity.commonEnum.InstrumentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InstrumentEventPayload {
    private String eventType;
    private UUID instrumentId;
    private String name;
    private String model;
    private String serialNumber;
    private String location;
    private String status; // Using String to match the enum name for JSON serialization
}
