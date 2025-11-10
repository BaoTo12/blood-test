package com.intern.instrument_service_backend.dto.events;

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
    private String status;
}
