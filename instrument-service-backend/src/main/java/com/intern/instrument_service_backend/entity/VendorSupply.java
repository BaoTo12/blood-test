package com.intern.instrument_service_backend.entity;

import com.intern.instrument_service_backend.entity.status.ReagentType;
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

    @Enumerated(EnumType.STRING)
    @Column(name = "reagent_type", nullable = false, length = 50)
    private ReagentType reagentType;

    @Column(name = "vendor_name", nullable = false)
    private String vendorName;

    @Column(name = "vendor_id")
    private String vendorId;

    @Column(name = "po_number", nullable = false)
    private String poNumber;

    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    @Column(name = "receipt_date", nullable = false)
    private LocalDate receiptDate;

    @Column(name = "quantity_received", nullable = false, precision = 10, scale = 2)
    private BigDecimal quantityReceived;

    @Column(nullable = false, length = 20)
    private String unit;

    @Column(name = "lot_number", nullable = false, length = 100)
    private String lotNumber;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "received_by", nullable = false)
    private UUID receivedBy;

    @Column(name = "storage_location")
    private String storageLocation;

    @Column(length = 50)
    private String status = "RECEIVED";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reagent_id")
    private Reagent reagent;
}
