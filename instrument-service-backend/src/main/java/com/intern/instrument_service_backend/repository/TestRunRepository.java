package com.intern.instrument_service_backend.repository;

import com.intern.instrument_service_backend.entity.TestRun;
import com.intern.instrument_service_backend.entity.commonEnum.RunStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface TestRunRepository extends JpaRepository<TestRun, UUID> {
    List<TestRun> findByInstrumentIdAndStatus(UUID instrumentId, RunStatus status);
    List<TestRun> findByStartedAtBetween(LocalDateTime startDateTime, LocalDateTime endDateTime);
}
