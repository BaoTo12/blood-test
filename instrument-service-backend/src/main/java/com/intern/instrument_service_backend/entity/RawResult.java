package com.intern.instrument_service_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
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
@Table(name = "raw_results")
public class RawResult extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instrument_id", nullable = false)
    private Instrument instrument;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "run_id", nullable = false)
    private TestRun runId;

    @Column(name = "test_order_id")
    private UUID testOrderId;

    @Column(nullable = false)
    private String barcode;

    @Column(name = "hl7_message", nullable = false)
    private String hl7Message;

    @Column(name = "sent_to_monitoring")
    private Boolean sentToMonitoring = false;

    @Column(name = "sent_to_test_order")
    private Boolean sentToTestOrder = false;

    @Column(name = "monitoring_ack_at")
    private LocalDateTime monitoringAckAt;

    @Column(name = "test_order_ack_at")
    private LocalDateTime testOrderAckAt;

    // can_delete is a GENERATED ALWAYS AS field in SQL, so it's read-only in JPA
    @Column(name = "can_delete", insertable = false, updatable = false)
    private Boolean canDelete;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by")
    private UUID deletedBy;
}
