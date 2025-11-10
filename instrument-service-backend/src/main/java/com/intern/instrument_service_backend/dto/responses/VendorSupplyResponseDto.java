package com.intern.instrument_service_backend.dto.responses;

import com.intern.instrument_service_backend.entity.ReagentBatch;
import com.intern.instrument_service_backend.entity.Vendor;
import com.intern.instrument_service_backend.entity.VendorSupply;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class VendorSupplyResponseDto {
    private UUID id;
    private Vendor vendor;
    private ReagentBatch reagentBatch;
    private String poNumber;
    private LocalDate orderDate;
    private LocalDate receiptDate;
    private Double quantityReceived;
    private UUID receivedBy;
    private String storageLocation;
    private String status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
