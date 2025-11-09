package com.intern.instrument_service_backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intern.instrument_service_backend.dto.events.InstrumentEventPayload;
import com.intern.instrument_service_backend.dto.requests.RawResultCreateDto;
import com.intern.instrument_service_backend.dto.requests.TestRunCreateDto;
import com.intern.instrument_service_backend.dto.responses.RawResultResponseDto;
import com.intern.instrument_service_backend.dto.responses.TestRunResponseDto;
import com.intern.instrument_service_backend.entity.Instrument;
import com.intern.instrument_service_backend.entity.InstrumentEvent;
import com.intern.instrument_service_backend.entity.RawResult;
import com.intern.instrument_service_backend.entity.ReagentInstallation;
import com.intern.instrument_service_backend.entity.ReagentUsage;
import com.intern.instrument_service_backend.entity.TestRun;
import com.intern.instrument_service_backend.entity.commonEnum.ConfigScope;
import com.intern.instrument_service_backend.entity.commonEnum.InstrumentStatus;
import com.intern.instrument_service_backend.entity.commonEnum.RunStatus;
import com.intern.instrument_service_backend.exception.AppException;
import com.intern.instrument_service_backend.exception.ErrorCode;
import com.intern.instrument_service_backend.mapper.RawResultMapper;
import com.intern.instrument_service_backend.mapper.TestRunMapper;
import com.intern.instrument_service_backend.repository.ConfigurationRepository;
import com.intern.instrument_service_backend.repository.InstrumentEventRepository;
import com.intern.instrument_service_backend.repository.InstrumentRepository;
import com.intern.instrument_service_backend.repository.RawResultRepository;
import com.intern.instrument_service_backend.repository.ReagentInstallationRepository;
import com.intern.instrument_service_backend.repository.ReagentUsageRepository;
import com.intern.instrument_service_backend.repository.TestRunRepository;
import com.intern.instrument_service_backend.service.TestRunService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class TestRunServiceImpl implements TestRunService {

    private final TestRunRepository testRunRepository;
    private final InstrumentRepository instrumentRepository;
    private final ConfigurationRepository configurationRepository;
    private final ReagentInstallationRepository reagentInstallationRepository;
    private final InstrumentEventRepository instrumentEventRepository;
    private final RawResultRepository rawResultRepository;
    private final ReagentUsageRepository reagentUsageRepository;
    private final TestRunMapper testRunMapper;
    private final RawResultMapper rawResultMapper;
    private final ObjectMapper objectMapper;



    @Override
    @Transactional
    public TestRunResponseDto startTestRun(TestRunCreateDto dto) {
        // 1. Validate instrument status
        Instrument instrument = instrumentRepository.findById(dto.getInstrumentId())
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with ID: " + dto.getInstrumentId()));

        if (instrument.getStatus() != InstrumentStatus.READY) {
            throw new AppException(ErrorCode.INVALID_INSTRUMENT_STATUS, "Instrument is not READY to start a test run. Current status: " + instrument.getStatus());
        }

        // 2. Check for active test runs
        boolean hasRunningTests = testRunRepository.findByInstrumentIdAndStatus(dto.getInstrumentId(), RunStatus.RUNNING).stream().anyMatch(tr -> tr.getCompletedAt() == null);
        if (hasRunningTests) {
            throw new AppException(ErrorCode.ACTIVE_TEST_RUN_EXISTS, "An active test run is already in progress for instrument with ID: " + dto.getInstrumentId());
        }

        // 3. Ensure reagents (simplified for now, full implementation is complex)
        // This is a placeholder for a more detailed reagent sufficiency check.
        // It would involve:
        //   a. Fetching reagent consumption configuration for the instrument model (from configurations table).
        //   b. Fetching current reagent levels from reagent_installations for the instrument.
        //   c. Calculating if estimatedSamples * consumption_per_sample is available.
        // For now, we'll assume sufficient reagents if the instrument is READY.
        log.info("Reagent sufficiency check placeholder for instrument ID: {}", dto.getInstrumentId());

        // 4. Insert test_runs with status = 'RUNNING'
        TestRun testRun = testRunMapper.toEntity(dto);
        testRun.setRunId(UUID.randomUUID().toString()); // Generate a unique run_id
        testRun.setStatus(RunStatus.RUNNING);
        testRun.setStartedAt(LocalDateTime.now());
        testRun.setTotalSamples(dto.getBarcodes().size()); // Assuming estimatedSamples is based on barcodes
        testRun = testRunRepository.save(testRun);
        log.info("Test run started successfully with ID: {} for instrument ID: {}", testRun.getId(), instrument.getId());

        // 5. Update instruments status to 'PROCESSING'
        instrument.setStatus(InstrumentStatus.PROCESSING);
        instrumentRepository.save(instrument);
        log.info("Instrument ID: {} status updated to PROCESSING.", instrument.getId());

        // 6. Insert instrument_events (RUN_STARTED)
        try {
            InstrumentEvent instrumentEvent = new InstrumentEvent();
            instrumentEvent.setInstrumentId(instrument.getId());
            instrumentEvent.setPreviousStatus(InstrumentStatus.READY);
            instrumentEvent.setNewStatus(InstrumentStatus.PROCESSING);
            instrumentEvent.setReason("Test run started");
            instrumentEvent.setActor(dto.getOperatorId());
            instrumentEvent.setCreatedAt(LocalDateTime.now());

            String payload = objectMapper.writeValueAsString(
                new InstrumentEventPayload(
                    "RUN_STARTED",
                    instrument.getId(),
                    instrument.getName(),
                    instrument.getModel(),
                    instrument.getSerialNumber(),
                    instrument.getLocation(),
                    instrument.getStatus().name()
                )
            );
            instrumentEvent.setPayload(payload);
            instrumentEventRepository.save(instrumentEvent);
            log.info("InstrumentEvent 'RUN_STARTED' logged for instrument ID: {}", instrument.getId());
        } catch (Exception e) {
            log.error("Failed to log RUN_STARTED event for instrument ID: {}", instrument.getId(), e);
        }

        // TODO: Publish event to message broker (test_runs.started)

        return testRunMapper.toDto(testRun);
    }

    @Override
    @Transactional
    public RawResultResponseDto processSample(UUID runId, RawResultCreateDto dto) {
        // 1. Validate test run existence and status
        TestRun testRun = testRunRepository.findById(runId)
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Test Run not found with ID: " + runId));

        if (testRun.getStatus() != RunStatus.RUNNING) {
            throw new AppException(ErrorCode.INVALID_TEST_RUN_STATUS, "Test Run is not RUNNING. Current status: " + testRun.getStatus());
        }

        // 2. Validate instrument existence
        Instrument instrument = instrumentRepository.findById(dto.getInstrumentId())
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with ID: " + dto.getInstrumentId()));

        // 3. Decrement reagent installation and record usage
        ReagentInstallation reagentInstallation = reagentInstallationRepository.findById(dto.getInstallationId())
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent Installation not found with ID: " + dto.getInstallationId()));

        // Atomicity: Use row-level locking (SELECT ... FOR UPDATE) - handled by @Transactional and JPA's default locking if configured
        if (reagentInstallation.getCurrentQuantity() < dto.getQuantityUsed()) {
            throw new AppException(ErrorCode.INSUFFICIENT_REAGENT_QUANTITY, "Insufficient reagent quantity in installation ID: " + dto.getInstallationId());
        }
        reagentInstallation.setCurrentQuantity(reagentInstallation.getCurrentQuantity() - dto.getQuantityUsed());
        reagentInstallationRepository.save(reagentInstallation);

        ReagentUsage reagentUsage = new ReagentUsage();
        reagentUsage.setRunId(runId);
        reagentUsage.setInstrumentId(dto.getInstrumentId());
        reagentUsage.setInstallationId(dto.getInstallationId());
        reagentUsage.setQuantityUsed(dto.getQuantityUsed());
        reagentUsage.setUnit(dto.getUnit());
        reagentUsage.setUsedAt(LocalDateTime.now());
        reagentUsageRepository.save(reagentUsage);

        // 4. Save raw result
        RawResult rawResult = rawResultMapper.toEntity(dto);
        rawResult.setRunId(runId);
        rawResult.setCreatedAt(LocalDateTime.now());
        rawResult.setSentToMonitoring(false); // Default
        rawResult.setSentToTestOrder(false); // Default
        rawResult = rawResultRepository.save(rawResult);
        log.info("Raw result saved for run ID: {} and barcode: {}", runId, dto.getBarcode());

        // 5. Publish event: test_results.new (placeholder)
        // TODO: Integrate with message broker to publish test_results.new
        // Example: messageBrokerService.publish("test_results.new", new TestResultEvent(rawResult.getId()));

        return rawResultMapper.toDto(rawResult);
    }

    @Override
    @Transactional
    public TestRunResponseDto endTestRun(UUID runId, TestRunEndDto dto) {
        // 1. Validate test run existence
        TestRun testRun = testRunRepository.findById(runId)
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Test Run not found with ID: " + runId));

        // 2. Validate instrument existence
        Instrument instrument = instrumentRepository.findById(testRun.getInstrumentId())
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with ID: " + testRun.getInstrumentId()));

        // 3. Update test_runs status and completed_at
        testRun.setStatus(dto.getFinalStatus());
        testRun.setCompletedAt(LocalDateTime.now());
        testRun.setNotes(dto.getNotes());
        testRunRepository.save(testRun);
        log.info("Test run ID: {} ended with status: {}", runId, dto.getFinalStatus());

        // 4. Update instrument status
        InstrumentStatus instrumentNewStatus;
        String eventType;
        if (dto.getFinalStatus() == RunStatus.COMPLETED) {
            instrumentNewStatus = InstrumentStatus.READY;
            eventType = "RUN_COMPLETED";
        } else {
            instrumentNewStatus = InstrumentStatus.MAINTENANCE; // If run failed, put instrument in maintenance
            eventType = "RUN_FAILED";
        }
        InstrumentStatus instrumentOldStatus = instrument.getStatus();
        instrument.setStatus(instrumentNewStatus);
        instrumentRepository.save(instrument);
        log.info("Instrument ID: {} status updated to {}.", instrument.getId(), instrumentNewStatus);

        // 5. Insert instrument_events
        try {
            InstrumentEvent instrumentEvent = new InstrumentEvent();
            instrumentEvent.setInstrumentId(instrument.getId());
            instrumentEvent.setPreviousStatus(instrumentOldStatus);
            instrumentEvent.setNewStatus(instrumentNewStatus);
            instrumentEvent.setReason("Test run " + dto.getFinalStatus().name().toLowerCase());
            // Placeholder for actor - assuming system or operator from test run
            instrumentEvent.setActor(testRun.getOperatorId());
            instrumentEvent.setCreatedAt(LocalDateTime.now());

            String payload = objectMapper.writeValueAsString(
                new InstrumentEventPayload(
                    eventType,
                    instrument.getId(),
                    instrument.getName(),
                    instrument.getModel(),
                    instrument.getSerialNumber(),
                    instrument.getLocation(),
                    instrumentNewStatus.name()
                )
            );
            instrumentEvent.setPayload(payload);
            instrumentEventRepository.save(instrumentEvent);
            log.info("InstrumentEvent '{}' logged for instrument ID: {}", eventType, instrument.getId());
        } catch (Exception e) {
            log.error("Failed to log {} event for instrument ID: {}", eventType, instrument.getId(), e);
        }

        // 6. Reagent low-level check (placeholder)
        // TODO: Implement reagent low-level check and create alerts if necessary

        // TODO: Publish event to message broker (test_runs.completed or test_runs.failed)

        return testRunMapper.toDto(testRun);
    }
}
