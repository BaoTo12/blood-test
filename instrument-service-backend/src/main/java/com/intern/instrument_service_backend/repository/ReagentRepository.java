package com.intern.instrument_service_backend.repository;

import com.intern.instrument_service_backend.entity.Reagent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReagentRepository extends JpaRepository<Reagent, UUID> {
    List<Reagent> findByInstrumentId(UUID instrumentId);
    Page<Reagent> findByInstrumentId(UUID instrumentId, Pageable pageable);
}
