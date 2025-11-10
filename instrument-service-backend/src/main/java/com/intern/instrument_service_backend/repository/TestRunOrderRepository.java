package com.intern.instrument_service_backend.repository;

import com.intern.instrument_service_backend.entity.TestRunOrder;
import com.intern.instrument_service_backend.entity.TestRunOrderKey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestRunOrderRepository extends JpaRepository<TestRunOrder, TestRunOrderKey> {
}
