package com.intern.instrument_service_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "instruments")
public class Instrument extends AuditableEntity {

    @Column(nullable = false)
    private String name;

    private String model;

    @Column(unique = true)
    private String serialNumber;

    @Column(nullable = false)
    private String status;

    @Column(columnDefinition = "jsonb")
    private String metadata;

    private LocalDateTime lastHeartbeat;
}
