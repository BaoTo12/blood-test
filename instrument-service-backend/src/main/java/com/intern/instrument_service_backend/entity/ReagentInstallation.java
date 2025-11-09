package com.intern.instrument_service_backend.entity;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentStatus;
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
@Table(name = "reagent_installations")
public class ReagentInstallation extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instrument_id", nullable = false)
    private Instrument instrument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false)
    private ReagentBatch reagentBatch;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReagentStatus status;

    @Column(name = "installed_quantity", nullable = false, precision = 10, scale = 2)
    private BigDecimal installedQuantity;

    @Column(name = "current_quantity", nullable = false, precision = 10, scale = 2)
    private BigDecimal currentQuantity;

    @Column(name = "unit", nullable = false, length = 20)
    private String unit;

    @Column(name = "installed_at", nullable = false)
    private LocalDateTime installedAt;

    @Column(name = "removed_at")
    private LocalDateTime removedAt;
}
