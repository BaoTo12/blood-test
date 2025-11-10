package com.intern.instrument_service_backend.dto.responses;

import lombok.Data;

import java.util.UUID;

@Data
public class TestRunOrderResponseDto {
    private UUID testOrderId;
    private String barcode;
}
