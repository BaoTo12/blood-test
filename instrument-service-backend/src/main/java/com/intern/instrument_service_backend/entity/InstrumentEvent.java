package com.intern.instrument_service_backend.entity;

import com.intern.instrument_service_backend.entity.status.InstrumentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "instrument_events")
public class InstrumentEvent extends AuditableEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instrument_id", nullable = false)
    private Instrument instrument;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    private InstrumentStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status")
    private InstrumentStatus newStatus;

    private String reason;

    @Column(name = "qc_passed")
    private Boolean qcPassed;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String payload;

    @Column(nullable = false)
    private UUID actor;
}
