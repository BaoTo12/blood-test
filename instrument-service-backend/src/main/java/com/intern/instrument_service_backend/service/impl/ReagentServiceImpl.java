package com.intern.instrument_service_backend.service.impl;

import com.intern.instrument_service_backend.dto.requests.ReagentCreateDto;
import com.intern.instrument_service_backend.dto.requests.ReagentPatchDto;
import com.intern.instrument_service_backend.dto.requests.ReagentUseDto;
import com.intern.instrument_service_backend.dto.responses.ReagentHistoryResponseDto;
import com.intern.instrument_service_backend.dto.responses.ReagentResponseDto;
import com.intern.instrument_service_backend.entity.Instrument;
import com.intern.instrument_service_backend.entity.Reagent;
import com.intern.instrument_service_backend.entity.ReagentHistory;
import com.intern.instrument_service_backend.entity.VendorSupply;
import com.intern.instrument_service_backend.entity.status.ReagentStatus;
import com.intern.instrument_service_backend.exception.AppException;
import com.intern.instrument_service_backend.exception.ErrorCode;
import com.intern.instrument_service_backend.mapper.ReagentMapper;
import com.intern.instrument_service_backend.repository.InstrumentRepository;
import com.intern.instrument_service_backend.repository.ReagentHistoryRepository;
import com.intern.instrument_service_backend.repository.ReagentRepository;
import com.intern.instrument_service_backend.repository.VendorSupplyRepository;
import com.intern.instrument_service_backend.service.ReagentService; // Added this import
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReagentServiceImpl implements ReagentService {

    private final ReagentRepository reagentRepository;
    private final ReagentHistoryRepository reagentHistoryRepository;
    private final InstrumentRepository instrumentRepository;
    private final VendorSupplyRepository vendorSupplyRepository; // Inject VendorSupplyRepository
    private final ReagentMapper reagentMapper;

    @Override
    @Transactional
    public ReagentResponseDto createReagent(UUID instrumentId, ReagentCreateDto dto) {
        log.info("Attempting to create reagent for instrument ID: {} with DTO: {}", instrumentId, dto);
        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> {
                    log.warn("Instrument not found with ID: {} during reagent creation.", instrumentId);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + instrumentId);
                });

        VendorSupply vendorSupply = vendorSupplyRepository.findById(dto.getVendorSupplyId())
                .orElseThrow(() -> {
                    log.warn("Vendor supply not found with ID: {} during reagent creation.", dto.getVendorSupplyId());
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Vendor supply not found with id: " + dto.getVendorSupplyId());
                });

        Reagent reagent = reagentMapper.toEntity(dto);
        reagent.setInstrument(instrument);
        reagent.setVendorId(vendorSupply);
        reagent.setStatus(ReagentStatus.INSTALLED);
        reagent.setCurrentQuantity(dto.getInitialQuantity());

        Reagent savedReagent = reagentRepository.save(reagent);
        log.info("Reagent created successfully with ID: {}", savedReagent.getId());

        // Log history
        reagentHistoryRepository.save(ReagentHistory.builder()
                .reagent(savedReagent)
                .eventType(ReagentStatus.INSTALLED)
                .newStatus(ReagentStatus.INSTALLED)
                .receivedBy(null)
                .createdAt(LocalDateTime.now())
                .build());
        log.info("Reagent history logged for new reagent ID: {}", savedReagent.getId());

        return reagentMapper.toDto(savedReagent);
    }

    @Override
    @Transactional
    public ReagentResponseDto updateReagent(UUID instrumentId, UUID reagentId, ReagentPatchDto dto) {
        log.info("Attempting to update reagent ID: {} for instrument ID: {} with DTO: {}", reagentId, instrumentId, dto);
        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> {
                    log.warn("Instrument not found with ID: {} during reagent update.", instrumentId);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + instrumentId);
                });

        Reagent reagent = reagentRepository.findById(reagentId)
                .orElseThrow(() -> {
                    log.warn("Reagent not found with ID: {} for instrument ID: {} during update.", reagentId, instrumentId);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent not found with id: " + reagentId);
                });

        if (!reagent.getInstrument().getId().equals(instrumentId)) {
            log.warn("Reagent ID: {} does not belong to instrument ID: {}.", reagentId, instrumentId);
            throw new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent " + reagentId + " not found for instrument " + instrumentId);
        }

        ReagentStatus oldStatus = reagent.getStatus();
        BigDecimal oldQuantity = reagent.getCurrentQuantity();

        // Apply updates from DTO
        if (dto.getReagentType() != null) reagent.setReagentType(dto.getReagentType());
        if (dto.getLotNumber() != null) reagent.setLotNumber(dto.getLotNumber());
        if (dto.getExpiryDate() != null) reagent.setExpiryDate(dto.getExpiryDate());
        if (dto.getUnit() != null) reagent.setUnit(dto.getUnit());
        if (dto.getVendorSupplyId() != null) {
            VendorSupply vendorSupply = vendorSupplyRepository.findById(dto.getVendorSupplyId())
                    .orElseThrow(() -> {
                        log.warn("Vendor supply not found with ID: {} during reagent update.", dto.getVendorSupplyId());
                        return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Vendor supply not found with id: " + dto.getVendorSupplyId());
                    });
            reagent.setVendorId(vendorSupply);
        }

        // Handle status change
        if (dto.getStatus() != null && !dto.getStatus().equals(oldStatus)) {
            log.info("Reagent ID: {} status changing from {} to {}.", reagentId, oldStatus, dto.getStatus());
            reagent.setStatus(dto.getStatus());
            reagentHistoryRepository.save(ReagentHistory.builder()
                    .reagent(reagent)
                    .eventType(dto.getStatus())
                    .previousStatus(oldStatus)
                    .newStatus(dto.getStatus())
                    .receivedBy(null)
                    .createdAt(LocalDateTime.now())
                    .build());
        }

        // Handle manual quantity adjustment
        if (dto.getCurrentQuantity() != null && dto.getCurrentQuantity().compareTo(oldQuantity) != 0) {
            log.info("Reagent ID: {} quantity changing from {} to {}.", reagentId, oldQuantity, dto.getCurrentQuantity());
            BigDecimal quantityChange = dto.getCurrentQuantity().subtract(oldQuantity);
            reagent.setCurrentQuantity(dto.getCurrentQuantity());
            reagentHistoryRepository.save(ReagentHistory.builder()
                    .reagent(reagent)
                    .eventType(ReagentStatus.INSTALLED)
                    .receivedBy(null)
                    .createdAt(LocalDateTime.now())
                    .build());
        }

        Reagent updatedReagent = reagentRepository.save(reagent);
        log.info("Reagent ID: {} updated successfully.", updatedReagent.getId());
        return reagentMapper.toDto(updatedReagent);
    }

    public void removeReagent(UUID instrumentId, UUID reagentId) {
        log.info("Attempting to remove reagent ID: {} from instrument ID: {}", reagentId, instrumentId);
        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> {
                    log.warn("Instrument not found with ID: {} during reagent removal.", instrumentId);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + instrumentId);
                });

        Reagent reagent = reagentRepository.findById(reagentId)
                .orElseThrow(() -> {
                    log.warn("Reagent not found with ID: {} for instrument ID: {} during removal.", reagentId, instrumentId);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent not found with id: " + reagentId);
                });

        if (!reagent.getInstrument().getId().equals(instrumentId)) {
            log.warn("Reagent ID: {} does not belong to instrument ID: {} for removal.", reagentId, instrumentId);
            throw new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent " + reagentId + " not found for instrument " + instrumentId);
        }

        // Set status to REMOVED (soft delete)
        ReagentStatus oldStatus = reagent.getStatus();
        reagent.setStatus(ReagentStatus.REMOVED);
        reagentRepository.save(reagent);
        log.info("Reagent ID: {} status set to REMOVED.", reagentId);

        // Log history
        reagentHistoryRepository.save(ReagentHistory.builder()
                .reagent(reagent)
                .eventType(ReagentStatus.REMOVED)
                .previousStatus(oldStatus)
                .newStatus(ReagentStatus.REMOVED)
                .receivedBy(null)
                .createdAt(LocalDateTime.now())
                .build());
        log.info("Reagent history logged for removed reagent ID: {}", reagentId);
    }

    public ReagentResponseDto useReagent(UUID instrumentId, UUID reagentId, ReagentUseDto dto) {
        log.info("Attempting to use reagent ID: {} for instrument ID: {} with quantity: {}", reagentId, instrumentId, dto.getQuantityUsed());
        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> {
                    log.warn("Instrument not found with ID: {} during reagent usage.", instrumentId);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + instrumentId);
                });

        Reagent reagent = reagentRepository.findById(reagentId)
                .orElseThrow(() -> {
                    log.warn("Reagent not found with ID: {} for instrument ID: {} during usage.", reagentId, instrumentId);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent not found with id: " + reagentId);
                });

        if (!reagent.getInstrument().getId().equals(instrumentId)) {
            log.warn("Reagent ID: {} does not belong to instrument ID: {} for usage.", reagentId, instrumentId);
            throw new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent " + reagentId + " not found for instrument " + instrumentId);
        }

        BigDecimal quantityToUse = dto.getQuantityUsed();
        BigDecimal currentQuantity = reagent.getCurrentQuantity();

        if (currentQuantity.compareTo(quantityToUse) < 0) {
            log.warn("Insufficient reagent quantity for reagent ID: {}. Available: {}, Requested: {}", reagentId, currentQuantity, quantityToUse);
            throw new AppException(ErrorCode.INSUFFICIENT_REAGENTS, "Insufficient quantity of reagent " + reagentId + ". Available: " + currentQuantity + ", Requested: " + quantityToUse);
        }

        BigDecimal newQuantity = currentQuantity.subtract(quantityToUse);
        reagent.setCurrentQuantity(newQuantity);
        Reagent updatedReagent = reagentRepository.save(reagent);
        log.info("Reagent ID: {} used successfully. New quantity: {}", reagentId, newQuantity);

        // Log history
        reagentHistoryRepository.save(ReagentHistory.builder()
                .reagent(reagent)
                .eventType(ReagentStatus.IN_USE)
                .receivedBy(dto.getOperatorId())
                .createdAt(LocalDateTime.now())
                .build());
        log.info("Reagent history logged for usage of reagent ID: {}", reagentId);

        // TODO: Implement REAGENT_LOW event publishing if quantity falls below threshold
        // This would involve reading a configuration for the threshold and publishing an event to a message broker.

        return reagentMapper.toDto(updatedReagent);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReagentResponseDto> getReagentsByInstrument(UUID instrumentId, Pageable pageable) {
        log.info("Fetching reagents for instrument ID: {} with pageable: {}", instrumentId, pageable);
        instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> {
                    log.warn("Instrument not found with ID: {} during fetching reagents.", instrumentId);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + instrumentId);
                });

        Page<Reagent> reagents = reagentRepository.findByInstrumentId(instrumentId, pageable);
        log.info("Found {} reagents for instrument ID: {}.", reagents.getTotalElements(), instrumentId);
        return reagents.map(reagentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ReagentResponseDto getReagentById(UUID instrumentId, UUID reagentId) {
        log.info("Fetching reagent ID: {} for instrument ID: {}", reagentId, instrumentId);
        instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> {
                    log.warn("Instrument not found with ID: {} during fetching reagent by ID.", instrumentId);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + instrumentId);
                });

        Reagent reagent = reagentRepository.findById(reagentId)
                .orElseThrow(() -> {
                    log.warn("Reagent not found with ID: {} for instrument ID: {} during fetching by ID.", reagentId, instrumentId);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent not found with id: " + reagentId);
                });

        if (!reagent.getInstrument().getId().equals(instrumentId)) {
            log.warn("Reagent ID: {} does not belong to instrument ID: {} during fetching by ID.", reagentId, instrumentId);
            throw new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent " + reagentId + " not found for instrument " + instrumentId);
        }
        log.info("Successfully fetched reagent ID: {} for instrument ID: {}.", reagentId, instrumentId);
        return reagentMapper.toDto(reagent);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReagentHistoryResponseDto> getReagentHistory(String vendor, LocalDateTime from, LocalDateTime to, Pageable pageable) {
        log.info("Fetching reagent history with vendor: {}, from: {}, to: {}, pageable: {}", vendor, from, to, pageable);
        // TODO: Implement filtering by vendor, from, to
        Page<ReagentHistory> history = reagentHistoryRepository.findAll(pageable);
        log.info("Found {} reagent history entries.", history.getTotalElements());
        return history.map(reagentMapper::toHistoryDto);
    }
}