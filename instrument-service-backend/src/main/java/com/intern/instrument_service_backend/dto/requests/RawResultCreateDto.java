package com.intern.instrument_service_backend.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.UUID;

@Data
public class RawResultCreateDto {
    @NotNull(message = "Instrument ID cannot be null")
    private UUID instrumentId;

    @NotBlank(message = "Barcode cannot be blank")
    private String barcode;

    @NotBlank(message = "HL7 message cannot be blank")
    private String hl7Message;

    @NotNull(message = "Reagent installation ID cannot be null")
    private UUID installationId;

    @NotNull(message = "Quantity used cannot be null")
    @Positive(message = "Quantity used must be positive")
    private Double quantityUsed;

    @NotBlank(message = "Unit cannot be blank")
    private String unit;
}
