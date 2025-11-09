package com.intern.instrument_service_backend.entity;

import com.intern.instrument_service_backend.entity.status.ReagentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "reagent_history")
public class ReagentHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reagent_id", nullable = false)
    private Reagent reagent;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private ReagentStatus eventType;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    private ReagentStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status")
    private ReagentStatus newStatus;

    @Column(name = "received_by", nullable = false)
    private UUID receivedBy;

    @Column(columnDefinition = "jsonb")
    private String metadata;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
