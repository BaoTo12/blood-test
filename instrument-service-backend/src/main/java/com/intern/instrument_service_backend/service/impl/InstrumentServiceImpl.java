package com.intern.instrument_service_backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intern.instrument_service_backend.dto.events.InstrumentEventPayload;
import com.intern.instrument_service_backend.dto.requests.InstrumentCreateDto;
import com.intern.instrument_service_backend.dto.requests.InstrumentModeUpdateDto;
import com.intern.instrument_service_backend.dto.requests.InstrumentUpdateDto;
import com.intern.instrument_service_backend.dto.responses.InstrumentResponseDto;
import com.intern.instrument_service_backend.entity.Instrument;
import com.intern.instrument_service_backend.entity.InstrumentEvent;
import com.intern.instrument_service_backend.entity.commonEnum.InstrumentStatus;
import com.intern.instrument_service_backend.entity.commonEnum.RunStatus;
import com.intern.instrument_service_backend.exception.AppException;
import com.intern.instrument_service_backend.exception.ErrorCode;
import com.intern.instrument_service_backend.mapper.InstrumentMapper;
import com.intern.instrument_service_backend.repository.ConfigurationRepository;
import com.intern.instrument_service_backend.repository.InstrumentEventRepository;
import com.intern.instrument_service_backend.repository.InstrumentRepository;
import com.intern.instrument_service_backend.repository.TestRunRepository;
import com.intern.instrument_service_backend.service.InstrumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InstrumentServiceImpl implements InstrumentService {

    private final InstrumentRepository instrumentRepository;
    private final InstrumentMapper instrumentMapper;
    private final InstrumentEventRepository instrumentEventRepository;
    private final ConfigurationRepository configurationRepository;
    private final TestRunRepository testRunRepository;
    private final ObjectMapper objectMapper;


    @Transactional
    public InstrumentResponseDto createInstrument(InstrumentCreateDto dto) {
        log.info("Attempting to create instrument with serial number: {} and model: {}", dto.getSerialNumber(), dto.getModel());

        // 1. Validate uniqueness of serial number and model
        Optional<Instrument> existingInstrument = instrumentRepository.findBySerialNumberAndModel(dto.getSerialNumber(), dto.getModel());
        if (existingInstrument.isPresent()) {
            log.warn("Duplicate instrument creation attempt for serial number: {} and model: {}", dto.getSerialNumber(), dto.getModel());
            throw new AppException(ErrorCode.DUPLICATE_INSTRUMENT, "Instrument with serial number '" + dto.getSerialNumber() + "' and model '" + dto.getModel() + "' already exists.");
        }

        // Validate if model is allowed in configuration
        // Check for SPECIFIC configuration for reagent_usage for this model
//        boolean modelConfigExists = configurationRepository.findByKeyAndScopeAndInstrumentModel("reagent_usage", ConfigScope.SPECIFIC, dto.getModel()).isPresent();
//        if (!modelConfigExists) {
//            // If no SPECIFIC config, check for a GENERAL config for reagent_usage
//            modelConfigExists = configurationRepository.findByKeyAndScope("reagent_usage", ConfigScope.GENERAL).isPresent();
//        }
//        if (!modelConfigExists) {
//            log.warn("Instrument model '{}' is not configured for reagent usage. Creation blocked.", dto.getModel());
//            throw new AppException(ErrorCode.INVALID_INSTRUMENT_MODEL, "Instrument model '" + dto.getModel() + "' is not configured in the system.");
//        }

        // ? Create and save the instrument

        Instrument instrument = instrumentMapper.toEntity(dto);
        log.info("Saving new instrument: {}", instrument);
        instrument = instrumentRepository.save(instrument);
        log.info("Instrument created successfully with ID: {}", instrument.getId());

        // ? Insert into instrument_events
        try {
            InstrumentEvent instrumentEvent = InstrumentEvent.builder()
                    .instrument(instrument)
                    .previousStatus(null)
                    .newStatus(instrument.getStatus())
                    .reason("Add new instrument")
                    .qcPassed(null)
                    .actor(UUID.fromString("00000000-0000-0000-0000-000000000001")) // ? change later
                    .build();

            instrumentEventRepository.save(instrumentEvent);
            log.info("InstrumentEvent 'INSTRUMENT_ADDED' logged for instrument ID: {}", instrument.getId());
        } catch (Exception e) {
            log.error("Failed to log INSTRUMENT_ADDED event for instrument ID: {}", instrument.getId(), e);
        }

        // 5. Publish event to message broker (placeholder)
        // TODO: Integrate with message broker (e.g., Kafka, RabbitMQ) to publish instrument.events
        return instrumentMapper.toDto(instrument);
    }

    @Override
    @Transactional(readOnly = true)
    public InstrumentResponseDto getInstrumentById(UUID id) {
        log.info("Fetching instrument with ID: {}", id);
        Instrument instrument = instrumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Instrument not found with ID: {}", id);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + id);
                });
        log.info("Successfully fetched instrument with ID: {}", id);
        return instrumentMapper.toDto(instrument);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstrumentResponseDto> getAllInstruments() {
        log.info("Fetching all instruments.");
        List<InstrumentResponseDto> instruments = instrumentRepository.findAll().stream().map(instrumentMapper::toDto).toList();
        log.info("Found {} instruments.", instruments.size());
        return instruments;
    }

    @Override
    @Transactional
    public InstrumentResponseDto updateInstrument(UUID id, InstrumentUpdateDto dto) {
        log.info("Attempting to update instrument with ID: {}", id);
        Instrument instrument = instrumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Instrument not found with ID: {} for update.", id);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + id);
                });

        instrumentMapper.updateEntityFromDto(dto, instrument);
        log.info("Saving updated instrument with ID: {}", instrument.getId());
        instrument = instrumentRepository.save(instrument);
        log.info("Instrument with ID: {} updated successfully.", instrument.getId());
        return instrumentMapper.toDto(instrument);
    }


    @Override
    @Transactional
    public InstrumentResponseDto changeInstrumentMode(UUID id, InstrumentModeUpdateDto dto) {
        log.info("Attempting to change mode for instrument with ID: {} to new status: {}", id, dto.getNewStatus());

        Instrument instrument = instrumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Instrument not found with ID: {} for mode change.", id);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + id);
                });

        InstrumentStatus oldStatus = instrument.getStatus();
        InstrumentStatus newStatus = dto.getNewStatus();

        // validation when change to maintenance
        if (newStatus == InstrumentStatus.MAINTENANCE) {
            if (dto.getReason() == null || dto.getReason().isBlank()) {
                throw new AppException(ErrorCode.VALIDATION_ERROR, "Reason is required when changing instrument status to MAINTENANCE.");
            }
            // Cannot change to MAINTENANCE if test_runs has a RUNNING record for the instrument
            boolean hasRunningTests = testRunRepository.findByInstrumentIdAndStatus(id, RunStatus.RUNNING).stream().anyMatch(tr -> tr.getCompletedAt() == null);
            if (hasRunningTests) {
                throw new AppException(ErrorCode.INVALID_INSTRUMENT_STATUS_TRANSITION, "Cannot change instrument to MAINTENANCE while there are active running tests.");
            }
        } else if (newStatus == InstrumentStatus.READY) {
            // Transition to READY requires QC check
            if (dto.getQcPassed() == null || !dto.getQcPassed()) {
                throw new AppException(ErrorCode.VALIDATION_ERROR, "QC status (qcPassed) check is not valid  when changing instrument status to READY.");
            }
        }

        instrument.setStatus(newStatus);
        instrument = instrumentRepository.save(instrument);
        log.info("Instrument with ID: {} mode changed successfully from {} to {}.", id, oldStatus, newStatus);

        // Insert into instrument_events
        try {
            InstrumentEvent instrumentEvent = InstrumentEvent.builder()
                    .instrument(instrument)
                    .previousStatus(oldStatus)
                    .newStatus(newStatus)
                    .reason(dto.getReason())
                    .qcPassed(dto.getQcPassed())
                    .actor(UUID.fromString("00000000-0000-0000-0000-000000000001")) // ? change later
                    .build();

            instrumentEventRepository.save(instrumentEvent);
            log.info("InstrumentEvent 'INSTRUMENT_MODE_CHANGE' logged for instrument ID: {}", instrument.getId());
        } catch (Exception e) {
            log.error("Failed to log INSTRUMENT_MODE_CHANGE event for instrument ID: {}", instrument.getId(), e);
        }

        // Publish event to message broker
        // TODO: Integrate with message broker (e.g., Kafka, RabbitMQ) to publish instrument.mode.change
        return instrumentMapper.toDto(instrument);
    }

    @Override
    @Transactional
    public void deleteInstrument(UUID id) {
        log.info("Attempting to delete instrument with ID: {}", id);
        if (!instrumentRepository.existsById(id)) {
            log.warn("Instrument not found with ID: {} for deletion.", id);
            throw new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + id);
        }
        instrumentRepository.deleteById(id);
        log.info("Instrument with ID: {} deleted successfully.", id);
    }


}
