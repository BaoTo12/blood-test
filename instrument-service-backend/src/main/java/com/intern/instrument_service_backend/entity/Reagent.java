package com.intern.instrument_service_backend.entity;

import com.intern.instrument_service_backend.entity.status.ReagentStatus;
import com.intern.instrument_service_backend.entity.status.ReagentType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "reagents")
public class Reagent extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instrument_id", nullable = false)
    private Instrument instrument;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ReagentType reagentType;

    @Column(name = "lot_number",nullable = false, length = 100)
    private String lotNumber;

    @Column(nullable = false)
    private LocalDate expiryDate;

    @Column(name = "initial_quantity", nullable = false, precision = 10, scale = 2)
    private BigDecimal initialQuantity;

    @Column(name = "current_quantity", nullable = false, precision = 10, scale = 2)
    private BigDecimal currentQuantity;

    @Column(nullable = false, length = 20)
    private String unit;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private VendorSupply vendorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReagentStatus status = ReagentStatus.INSTALLED;
}
