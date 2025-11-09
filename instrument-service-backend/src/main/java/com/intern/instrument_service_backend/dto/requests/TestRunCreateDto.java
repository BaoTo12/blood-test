package com.intern.instrument_service_backend.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class TestRunCreateDto {
    @NotNull(message = "Instrument ID cannot be null")
    private UUID instrumentId;

    @NotNull(message = "Operator ID cannot be null")
    private UUID operatorId;

    @NotNull(message = "Barcodes list cannot be null")
    @Size(min = 1, message = "At least one barcode is required")
    private List<String> barcodes;

    private Integer estimatedSamples; // Optional, can be derived from barcodes.size()
}
