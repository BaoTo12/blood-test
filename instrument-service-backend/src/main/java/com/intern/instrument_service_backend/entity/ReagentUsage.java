package com.intern.instrument_service_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "reagent_usage")
public class ReagentUsage extends AuditableEntity {

    @OneToOne
    @JoinColumn(name = "run_id", nullable = false)
    private TestRun runId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instrument_id", nullable = false)
    private Instrument instrument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reagent_id", nullable = false)
    private Reagent reagent;

    @Column(name = "test_order_id")
    private String testOrderId;

    private String barcode;

    @Column(name = "quantity_used", nullable = false, precision = 10, scale = 2)
    private BigDecimal quantityUsed;

    @Column(nullable = false, length = 20)
    private String unit;

    @Column(name = "used_at", updatable = false)
    private LocalDateTime usedAt;
}
