package com.intern.instrument_service_backend.repository;

import com.intern.instrument_service_backend.entity.ReagentBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReagentBatchRepository extends JpaRepository<ReagentBatch, UUID> {
    Optional<ReagentBatch> findByLotNumber(String lotNumber);
}
