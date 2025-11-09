package com.intern.instrument_service_backend.entity;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentStatus;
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
@Table(name = "reagent_history")
public class ReagentHistory extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "installation_id", nullable = false)
    private ReagentInstallation installation;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    private ReagentStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status")
    private ReagentStatus newStatus;

    @Column(name = "operator_id")
    private UUID operatorId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String metadata;
}