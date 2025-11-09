package com.intern.instrument_service_backend.dto.responses;

import com.intern.instrument_service_backend.entity.status.ReagentType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class VendorSupplyResponseDto {
    private UUID id;
    private ReagentType reagentType;
    private UUID reagentId; // Assuming we'll map reagent.id to reagentId
    private String vendorName;
    private String vendorId;
    private String poNumber;
    private LocalDate orderDate;
    private LocalDate receiptDate;
    private BigDecimal quantityReceived;
    private String unit;
    private String lotNumber;
    private LocalDate expiryDate;
    private UUID receivedBy;
    private String storageLocation;
    private String status;
    private LocalDateTime createdAt;
}
