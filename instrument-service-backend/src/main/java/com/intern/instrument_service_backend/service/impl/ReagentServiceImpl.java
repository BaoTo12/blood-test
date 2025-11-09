package com.intern.instrument_service_backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intern.instrument_service_backend.dto.events.InstrumentEventPayload;
import com.intern.instrument_service_backend.dto.requests.ReagentBatchCreateDto;
import com.intern.instrument_service_backend.dto.requests.ReagentCreateDto;
import com.intern.instrument_service_backend.dto.requests.ReagentInstallationCreateDto;
import com.intern.instrument_service_backend.dto.requests.ReagentPatchDto;
import com.intern.instrument_service_backend.dto.requests.ReagentUseDto;
import com.intern.instrument_service_backend.dto.responses.ReagentBatchResponseDto;
import com.intern.instrument_service_backend.dto.responses.ReagentHistoryResponseDto;
import com.intern.instrument_service_backend.dto.responses.ReagentInstallationResponseDto;
import com.intern.instrument_service_backend.dto.responses.ReagentResponseDto;
import com.intern.instrument_service_backend.entity.Instrument;
import com.intern.instrument_service_backend.entity.InstrumentEvent;
import com.intern.instrument_service_backend.entity.ReagentBatch;
import com.intern.instrument_service_backend.entity.ReagentInstallation;
import com.intern.instrument_service_backend.entity.commonEnum.ReagentStatus;
import com.intern.instrument_service_backend.exception.AppException;
import com.intern.instrument_service_backend.exception.ErrorCode;
import com.intern.instrument_service_backend.mapper.ReagentBatchMapper;
import com.intern.instrument_service_backend.mapper.ReagentInstallationMapper;
import com.intern.instrument_service_backend.repository.InstrumentEventRepository;
import com.intern.instrument_service_backend.repository.InstrumentRepository;
import com.intern.instrument_service_backend.repository.ReagentBatchRepository;
import com.intern.instrument_service_backend.repository.ReagentHistoryRepository;
import com.intern.instrument_service_backend.repository.ReagentInstallationRepository;
import com.intern.instrument_service_backend.repository.VendorSupplyRepository;
import com.intern.instrument_service_backend.service.ReagentService;
import com.intern.instrument_service_backend.service.VendorService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReagentServiceImpl implements ReagentService {

    ReagentHistoryRepository reagentHistoryRepository;
    InstrumentRepository instrumentRepository;
    VendorService vendorService;
    VendorSupplyRepository vendorSupplyRepository;
    ReagentBatchRepository reagentBatchRepository;
    ReagentBatchMapper reagentBatchMapper;
    ReagentInstallationRepository reagentInstallationRepository;
    ReagentInstallationMapper reagentInstallationMapper;
    InstrumentEventRepository instrumentEventRepository;
    ObjectMapper objectMapper;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReagentServiceImpl implements ReagentService {

    ReagentHistoryRepository reagentHistoryRepository;
    InstrumentRepository instrumentRepository;
    VendorService vendorService;
    VendorSupplyRepository vendorSupplyRepository;
    ReagentBatchRepository reagentBatchRepository;
    ReagentBatchMapper reagentBatchMapper;


    @Transactional
    public ReagentBatchResponseDto createReagentBatch(UUID vendorSupplyId, ReagentBatchCreateDto dto) {
        // 1. Validate vendor supply existence
        vendorSupplyRepository.findById(vendorSupplyId)
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Vendor Supply not found with ID: " + vendorSupplyId));

        // 2. Validate uniqueness of lot number
        if (reagentBatchRepository.findByLotNumber(dto.getLotNumber()).isPresent()) {
            throw new AppException(ErrorCode.DUPLICATE_REAGENT_BATCH, "Reagent Batch with lot number '" + dto.getLotNumber() + "' already exists.");
        }

        // 3. Validate expiry date
        if (dto.getExpiryDate().isBefore(LocalDate.now())) {
            throw new AppException(ErrorCode.INVALID_REAGENT_EXPIRY_DATE, "Reagent expiry date cannot be in the past.");
        }

        // 4. Map DTO to entity and set initial quantities
        ReagentBatch reagentBatch = reagentBatchMapper.toEntity(dto);
        reagentBatch.setVendorSupplyId(vendorSupplyId);
        reagentBatch.setRemainingQuantity(dto.getTotalQuantity()); // Initially, remaining quantity is total quantity

        // 5. Save reagent batch
        reagentBatch = reagentBatchRepository.save(reagentBatch);

        // 6. Log reagent history (placeholder for now)
        // TODO: Log a ReagentBatchCreated event in reagent_history

        return reagentBatchMapper.toDto(reagentBatch);
    }

    @Override
    @Transactional
    public ReagentBatchResponseDto createReagentBatch(UUID vendorSupplyId, ReagentBatchCreateDto dto) {
        // 1. Validate vendor supply existence
        vendorSupplyRepository.findById(vendorSupplyId)
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Vendor Supply not found with ID: " + vendorSupplyId));

        // 2. Validate uniqueness of lot number
        if (reagentBatchRepository.findByLotNumber(dto.getLotNumber()).isPresent()) {
            throw new AppException(ErrorCode.DUPLICATE_REAGENT_BATCH, "Reagent Batch with lot number '" + dto.getLotNumber() + "' already exists.");
        }

        // 3. Validate expiry date
        if (dto.getExpiryDate().isBefore(LocalDate.now())) {
            throw new AppException(ErrorCode.INVALID_REAGENT_EXPIRY_DATE, "Reagent expiry date cannot be in the past.");
        }

        // 4. Map DTO to entity and set initial quantities
        ReagentBatch reagentBatch = reagentBatchMapper.toEntity(dto);
        reagentBatch.setVendorSupplyId(vendorSupplyId);
        reagentBatch.setRemainingQuantity(dto.getTotalQuantity()); // Initially, remaining quantity is total quantity

        // 5. Save reagent batch
        reagentBatch = reagentBatchRepository.save(reagentBatch);

        // 6. Log reagent history (placeholder for now)
        // TODO: Log a ReagentBatchCreated event in reagent_history

        return reagentBatchMapper.toDto(reagentBatch);
    }

    @Override
    @Transactional
    public ReagentInstallationResponseDto installReagent(UUID instrumentId, ReagentInstallationCreateDto dto) {
        // 1. Validate instrument existence
        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with ID: " + instrumentId));

        // 2. Validate reagent batch existence
        ReagentBatch reagentBatch = reagentBatchRepository.findById(dto.getBatchId())
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent Batch not found with ID: " + dto.getBatchId()));

        // 3. Validations: expiry_date > today, installed_quantity <= batch.remaining_quantity
        if (reagentBatch.getExpiryDate().isBefore(LocalDate.now())) {
            throw new AppException(ErrorCode.INVALID_REAGENT_EXPIRY_DATE, "Cannot install an expired reagent batch.");
        }
        if (dto.getInstalledQuantity() > reagentBatch.getRemainingQuantity()) {
            throw new AppException(ErrorCode.INSUFFICIENT_REAGENT_QUANTITY, "Installed quantity exceeds remaining quantity in the batch.");
        }

        // 4. Create ReagentInstallation
        ReagentInstallation reagentInstallation = reagentInstallationMapper.toEntity(dto);
        reagentInstallation.setInstrumentId(instrumentId);
        reagentInstallation.setStatus(ReagentStatus.INSTALLED);
        reagentInstallation.setCurrentQuantity(dto.getInstalledQuantity()); // Initially current quantity is installed quantity
        reagentInstallation.setInstalledAt(LocalDateTime.now());
        reagentInstallation = reagentInstallationRepository.save(reagentInstallation);

        // 5. Update reagent_batches.remaining_quantity
        reagentBatch.setRemainingQuantity(reagentBatch.getRemainingQuantity() - dto.getInstalledQuantity());
        reagentBatchRepository.save(reagentBatch);

        // 6. Insert into reagent_history
        // TODO: Implement logging to reagent_history table

        // 7. Log an appropriate event in instrument_events
        try {
            InstrumentEvent instrumentEvent = new InstrumentEvent();
            instrumentEvent.setInstrumentId(instrumentId);
            instrumentEvent.setPreviousStatus(instrument.getStatus()); // Current instrument status
            instrumentEvent.setNewStatus(instrument.getStatus()); // Status doesn't change on installation
            instrumentEvent.setReason("Reagent installed");
            instrumentEvent.setActor(dto.getOperatorId());
            instrumentEvent.setCreatedAt(LocalDateTime.now());

            String payload = objectMapper.writeValueAsString(
                new InstrumentEventPayload(
                    "REAGENT_INSTALLED",
                    instrumentId,
                    instrument.getName(),
                    instrument.getModel(),
                    instrument.getSerialNumber(),
                    instrument.getLocation(),
                    instrument.getStatus().name()
                )
            );
            instrumentEvent.setPayload(payload);
            instrumentEventRepository.save(instrumentEvent);
            log.info("InstrumentEvent 'REAGENT_INSTALLED' logged for instrument ID: {}", instrumentId);
        } catch (Exception e) {
            log.error("Failed to log REAGENT_INSTALLED event for instrument ID: {}", instrumentId, e);
        }

        // TODO: Publish event to message broker

        return reagentInstallationMapper.toDto(reagentInstallation);
    }

    @Override
    public ReagentResponseDto createReagent(UUID instrumentId, ReagentCreateDto dto) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public ReagentResponseDto updateReagent(UUID instrumentId, UUID reagentId, ReagentPatchDto dto) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public void removeReagent(UUID instrumentId, UUID reagentId) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public ReagentResponseDto useReagent(UUID instrumentId, UUID reagentId, ReagentUseDto dto) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public Page<ReagentResponseDto> getReagentsByInstrument(UUID instrumentId, Pageable pageable) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public ReagentResponseDto getReagentById(UUID instrumentId, UUID reagentId) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public Page<ReagentHistoryResponseDto> getReagentHistory(String vendor, LocalDateTime from, LocalDateTime to, Pageable pageable) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
