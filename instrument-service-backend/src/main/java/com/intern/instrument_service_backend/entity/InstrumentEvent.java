package com.intern.instrument_service_backend.entity;

import com.intern.instrument_service_backend.entity.commonEnum.InstrumentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "instrument_events")
public class InstrumentEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instrument_id", nullable = false)
    private Instrument instrument;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "previous_status")
    private InstrumentStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private InstrumentStatus newStatus;

    private String reason;

    @Column(name = "qc_passed")
    private Boolean qcPassed;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String payload;

    @Column(nullable = false)
    private UUID actor;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
