package com.intern.instrument_service_backend.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intern.instrument_service_backend.dto.requests.RawResultCreateDto;
import com.intern.instrument_service_backend.dto.requests.TestRunCreateDto;
import com.intern.instrument_service_backend.dto.requests.TestRunEndDto;
import com.intern.instrument_service_backend.dto.responses.RawResultResponseDto;
import com.intern.instrument_service_backend.dto.responses.TestRunResponseDto;
import com.intern.instrument_service_backend.entity.*;
import com.intern.instrument_service_backend.entity.commonEnum.*;
import com.intern.instrument_service_backend.exception.AppException;
import com.intern.instrument_service_backend.exception.ErrorCode;
import com.intern.instrument_service_backend.mapper.RawResultMapper;
import com.intern.instrument_service_backend.mapper.TestRunMapper;
import com.intern.instrument_service_backend.repository.*;
import com.intern.instrument_service_backend.service.TestRunService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;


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
    private final TestRunOrderRepository testRunOrderRepository;
    private final TestRunMapper testRunMapper;
    private final RawResultMapper rawResultMapper;


    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public TestRunResponseDto createTestRun(TestRunCreateDto dto) {
        // Validate instrument status
        Instrument instrument = instrumentRepository.findById(dto.getInstrumentId())
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with ID: " + dto.getInstrumentId()));

        if (instrument.getStatus() != InstrumentStatus.READY) {
            throw new AppException(ErrorCode.INVALID_INSTRUMENT_STATUS, "Instrument is not READY to start a test run. Current status: " + instrument.getStatus());
        }

        //  Check for active test runs
        boolean hasRunningTests = testRunRepository.findByInstrumentIdAndStatus(dto.getInstrumentId(), RunStatus.RUNNING).stream().anyMatch(tr -> tr.getCompletedAt() == null);
        if (hasRunningTests) {
            throw new AppException(ErrorCode.ACTIVE_TEST_RUN_EXISTS, "An active test run is already in progress for instrument with ID: " + dto.getInstrumentId());
        }

        //  Ensure reagents levels are sufficient
        ensureReagentsAvailable(instrument, dto.getTestOrders().size(), dto.getReagentType());

        //  Insert test_runs with status = 'RUNNING'
        TestRun testRun = testRunMapper.toEntity(dto);
        testRun.setRunId(UUID.randomUUID().toString()); // Generate a unique run_id
        testRun.setStatus(RunStatus.RUNNING);
        testRun.setStartedAt(LocalDateTime.now());
        testRun.setTotalSamples(dto.getTestOrders().size());
        testRun.setInstrument(instrument);
        testRun = testRunRepository.save(testRun);
        log.info("Test run started successfully with ID: {} for instrument ID: {}", testRun.getId(), instrument.getId());

        // Save test run orders for this test run
        final TestRun finalTestRun = testRun;
        dto.getTestOrders().forEach(testOrderDto -> {
            TestRunOrder testRunOrder = new TestRunOrder();
            testRunOrder.setId(new TestRunOrderKey(finalTestRun.getId(), testOrderDto.getTestOrderId()));
            testRunOrder.setBarcode(testOrderDto.getBarcode());
            testRunOrderRepository.save(testRunOrder);
        });

        //  Update instruments status to 'PROCESSING'
        instrument.setStatus(InstrumentStatus.PROCESSING);
        instrumentRepository.save(instrument);
        log.info("Instrument ID: {} status updated to PROCESSING.", instrument.getId());

        // TODO: Publish event to message broker (test_runs.started)

        return testRunMapper.toDto(testRun);
    }

    private void ensureReagentsAvailable(Instrument instrument, int sampleCount, ReagentType reagentTypeDto) {

        // 1. Fetch reagent usage configuration
        Configuration configuration = configurationRepository
                .findByKeyAndScopeAndInstrumentModel("reagent_usage", ConfigScope.SPECIFIC, instrument.getModel())
                .orElseThrow(() -> new AppException(ErrorCode.CONFIGURATION_NOT_FOUND,
                        "Reagent usage configuration not found for model: " + instrument.getModel()));

        log.info("Configuration value: {}", configuration.getValue());

        // 2. Parse configuration into Map<String, String> because values contain ranges and units
        Map<String, String> rawConfig;
        try {
            rawConfig = objectMapper.readValue(configuration.getValue(), new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            throw new AppException(ErrorCode.INVALID_CONFIGURATION,
                    "Failed to parse reagent usage configuration: " + e.getMessage());
        }
        log.info("Raw configuration values: {}", rawConfig);
        // Convert config key to match enum name
        String reagentKey = reagentTypeDto.name().toLowerCase();

        if (!rawConfig.containsKey(reagentKey)) {
            throw new AppException(ErrorCode.INVALID_CONFIGURATION,
                    "No consumption config defined for reagent: " + reagentTypeDto);
        }

        // 3. Convert config string (e.g., "50-200μL", "1-2ml") into numeric µL consumption per sample
        double consumptionPerSample = parseConsumptionToMicroliters(rawConfig.get(reagentKey));
        log.info("ConsumptionPerSample: {}", consumptionPerSample);
        // 4. Calculate total required amount
        BigDecimal requiredAmount = BigDecimal.valueOf(consumptionPerSample * sampleCount);
        log.info("Required Amount: {}", requiredAmount);

        // 5. Find installed reagent of this type
        ReagentInstallation reagentInstallation = reagentInstallationRepository
                .findByInstrumentIdAndStatus(instrument.getId(), ReagentStatus.IN_USE)
                .stream()
                .filter(ir -> ir.getReagentBatch().getReagentType() == reagentTypeDto)
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND,
                        "Required reagent not installed: " + reagentTypeDto));

        // 6. Validate quantity
        String unit = reagentInstallation.getUnit();
        var currentAmount = reagentInstallation.getCurrentQuantity();
        currentAmount = switch (unit) {
            case "mL" -> currentAmount.multiply(BigDecimal.valueOf(1000));
            case "µL" -> currentAmount;
            default -> throw new AppException(ErrorCode.NOT_SUPPORT_UNIT, "Found unsupported unit: " + unit);
        };
        if (currentAmount.compareTo(requiredAmount) < 0) {
            throw new AppException(ErrorCode.INSUFFICIENT_REAGENT_QUANTITY,
                    String.format("Insufficient %s. Required: %.2f µL, Available: %.2f µL",
                            reagentTypeDto, requiredAmount.doubleValue(), reagentInstallation.getCurrentQuantity().doubleValue()));
        }

        log.info("Reagent check OK → {} requires {} µL total for {} samples",
                reagentTypeDto, requiredAmount.doubleValue(), sampleCount);
    }
    private double parseConsumptionToMicroliters(String value) {

        // Normalize input
        String lower = value.toLowerCase().trim();

        // Detect unit
        String unit;
        if (lower.contains("ml")) {
            unit = "ml";
        } else if (lower.contains("μl") || lower.contains("ul")) {
            unit = "μl";
        } else {
            throw new AppException(ErrorCode.INVALID_CONFIGURATION,
                    "Unknown unit in reagent config value: " + value);
        }

        // Extract numeric part (supports ranges)
        /*
        * "diluent" : "1-2ml"
            → numeric: "1-2" → min=1, max=2 → average = 1.5
            → unit = ml → convert → 1.5 * 1000 = 1500 µL
        * **/
        String numeric = lower.replaceAll("[^0-9\\-]", "");
        double amount = numeric.contains("-")
                ? (Double.parseDouble(numeric.split("-")[0]) + Double.parseDouble(numeric.split("-")[1])) / 2.0
                : Double.parseDouble(numeric);

        // Modern switch expression
        return switch (unit) {
            case "ml" -> amount * 1000;   // ml → µL
            case "μl" -> amount;          // already µL
            default -> throw new AppException(ErrorCode.INVALID_CONFIGURATION,
                    "Unsupported unit: " + unit);
        };
    }

    @Override
    @Transactional
    public RawResultResponseDto processTestRun(UUID runId, RawResultCreateDto dto) {
        // 1. Validate test run existence and status
        TestRun testRun = testRunRepository.findById(runId)
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Test Run not found with ID: " + runId));

        if (testRun.getStatus() != RunStatus.RUNNING) {
            throw new AppException(ErrorCode.INVALID_INSTRUMENT_STATUS, "Test Run is not RUNNING. Current status: " + testRun.getStatus());
        }

        // 2. Validate instrument existence
        Instrument instrument = instrumentRepository.findById(dto.getInstrumentId())
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with ID: " + dto.getInstrumentId()));

        // 3. Decrement reagent installation and record usage
        ReagentInstallation reagentInstallation = reagentInstallationRepository.findById(dto.getInstallationId())
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent Installation not found with ID: " + dto.getInstallationId()));

        // Atomicity: Use row-level locking (SELECT ... FOR UPDATE) - handled by @Transactional and JPA's default locking if configured
        if (reagentInstallation.getCurrentQuantity().compareTo(BigDecimal.valueOf(dto.getQuantityUsed())) < 0) {
            throw new AppException(ErrorCode.INSUFFICIENT_REAGENT_QUANTITY, "Insufficient reagent quantity in installation ID: " + dto.getInstallationId());
        }
        reagentInstallation.setCurrentQuantity(reagentInstallation.getCurrentQuantity().subtract(BigDecimal.valueOf(dto.getQuantityUsed())));
        reagentInstallationRepository.save(reagentInstallation);

        ReagentUsage reagentUsage = new ReagentUsage();
        reagentUsage.setTestRun(testRun);
        reagentUsage.setInstrument(instrument);
        reagentUsage.setInstallation(reagentInstallation);
        reagentUsage.setQuantityUsed(BigDecimal.valueOf(dto.getQuantityUsed()));
        reagentUsage.setUnit(dto.getUnit());
        reagentUsage.setCreatedAt(LocalDateTime.now());
        reagentUsageRepository.save(reagentUsage);

        // 4. Save raw result
        RawResult rawResult = rawResultMapper.toEntity(dto);
        rawResult.setRunId(testRun);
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
        Instrument instrument = instrumentRepository.findById(testRun.getInstrument().getId())
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with ID: " + testRun.getInstrument().getId()));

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
            instrumentEvent.setInstrument(instrument);
            instrumentEvent.setPreviousStatus(instrumentOldStatus);
            instrumentEvent.setNewStatus(instrumentNewStatus);
            instrumentEvent.setReason("Test run " + dto.getFinalStatus().name().toLowerCase());
            // Placeholder for actor - assuming system or operator from test run
            instrumentEvent.setActor(testRun.getOperatorId());
            instrumentEvent.setCreatedAt(LocalDateTime.now());

            instrumentEventRepository.save(instrumentEvent);
            log.info("InstrumentEvent '{}' logged for instrument ID: {}", eventType, instrument.getId());
        } catch (Exception e) {
            log.error("Failed to log {} event for instrument ID: {}", eventType, instrument.getId(), e);
        }

        // TODO: Publish event to message broker (test_runs.completed or test_runs.failed)

        return testRunMapper.toDto(testRun);
    }
}
