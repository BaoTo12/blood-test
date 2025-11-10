package com.intern.instrument_service_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TestRunOrderKey implements Serializable {

    @Column(name = "test_run_id")
    private UUID testRunId;

    @Column(name = "test_order_id")
    private UUID testOrderId;
}
