package com.intern.instrument_service_backend.entity;

import com.intern.instrument_service_backend.entity.commonEnum.VendorSupplyStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vendor_supplies")
public class VendorSupply extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reagent_batch_id", nullable = false)
    private ReagentBatch reagentBatch;

    @Column(name = "po_number", nullable = false)
    private String poNumber;

    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    @Column(name = "receipt_date", nullable = false)
    private LocalDate receiptDate;

    @Column(name = "received_by", nullable = false)
    private UUID receivedBy;
    @Column(name = "quantity_received", nullable = false)
    private BigDecimal quantityReceived;

    @Column(name = "storage_location")
    private String storageLocation;

    @Column(length = 50)
    private VendorSupplyStatus status = VendorSupplyStatus.PENDING;

    private String notes;
}
