package com.intern.instrument_service_backend.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class TestRunOrderCreateDto {
    @NotNull(message = "Test Order ID cannot be null")
    private UUID testOrderId;

    @NotBlank(message = "Barcode cannot be blank")
    private String barcode;
}
