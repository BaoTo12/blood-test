package com.intern.instrument_service_backend.repository;

import com.intern.instrument_service_backend.entity.InstrumentEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface InstrumentEventRepository extends JpaRepository<InstrumentEvent, UUID> {
}
