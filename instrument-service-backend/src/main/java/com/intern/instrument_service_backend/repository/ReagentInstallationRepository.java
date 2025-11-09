package com.intern.instrument_service_backend.repository;

import com.intern.instrument_service_backend.entity.ReagentInstallation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ReagentInstallationRepository extends JpaRepository<ReagentInstallation, UUID> {
}
