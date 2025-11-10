package com.intern.instrument_service_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "test_run_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TestRunOrder {

    @EmbeddedId
    private TestRunOrderKey id;

    @Column(name = "barcode", nullable = false)
    private String barcode;
}
