package com.intern.instrument_service_backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "reagent_history")
public class ReagentHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reagent_id", nullable = false)
    private Reagent reagent;

    @Column(nullable = false, length = 50)
    private String eventType;

    @Column(precision = 10, scale = 2)
    private BigDecimal quantityChange;

    private UUID runId;

    private UUID operatorId;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(columnDefinition = "jsonb")
    private String metadata;
}
