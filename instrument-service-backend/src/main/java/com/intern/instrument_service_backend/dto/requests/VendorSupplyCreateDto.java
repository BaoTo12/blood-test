package com.intern.instrument_service_backend.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class VendorSupplyCreateDto {
    @NotNull(message = "Vendor ID cannot be null")
    private UUID vendorId;

    @NotBlank(message = "PO Number cannot be blank")
    private String poNumber;

    @NotNull(message = "Order date cannot be null")
    private LocalDate orderDate;

    @NotNull(message = "Receipt date cannot be null")
    private LocalDate receiptDate;

    @NotNull(message = "Quantity received cannot be null")
    @Positive(message = "Quantity received must be positive")
    private Double quantityReceived;

    @NotNull(message = "Received by cannot be null")
    private UUID receivedBy;

    private String storageLocation;

    private String notes;
}
