package com.intern.instrument_service_backend.repository;

import com.intern.instrument_service_backend.entity.Instrument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

import java.util.Optional;

@Repository
public interface InstrumentRepository extends JpaRepository<Instrument, UUID> {
    Optional<Instrument> findBySerialNumberAndModel(String serialNumber, String model);
}
