package com.intern.instrument_service_backend.service.impl;

import com.intern.instrument_service_backend.dto.*;
import com.intern.instrument_service_backend.entity.Instrument;
import com.intern.instrument_service_backend.entity.Reagent;
import com.intern.instrument_service_backend.entity.ReagentHistory;
import com.intern.instrument_service_backend.entity.VendorSupply;
import com.intern.instrument_service_backend.entity.status.ReagentStatus;
import com.intern.instrument_service_backend.exception.InsufficientReagentException;
import com.intern.instrument_service_backend.exception.InstrumentNotFoundException;
import com.intern.instrument_service_backend.exception.ReagentNotFoundException;
import com.intern.instrument_service_backend.exception.VendorSupplyNotFoundException;
import com.intern.instrument_service_backend.mapper.ReagentMapper;
import com.intern.instrument_service_backend.repository.InstrumentRepository;
import com.intern.instrument_service_backend.repository.ReagentHistoryRepository;
import com.intern.instrument_service_backend.repository.ReagentRepository;
import com.intern.instrument_service_backend.repository.VendorSupplyRepository;
import com.intern.instrument_service_backend.service.ReagentService; // Added this import
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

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
        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> new InstrumentNotFoundException(instrumentId));

        VendorSupply vendorSupply = vendorSupplyRepository.findById(dto.getVendorSupplyId())
                .orElseThrow(() -> new VendorSupplyNotFoundException(dto.getVendorSupplyId()));

        Reagent reagent = reagentMapper.toEntity(dto);
        reagent.setInstrument(instrument);
        reagent.setVendorId(vendorSupply); // Set VendorSupply entity
        reagent.setStatus(ReagentStatus.INSTALLED); // Ensure status is INSTALLED on creation
        reagent.setCurrentQuantity(dto.getInitialQuantity()); // Set current quantity to initial quantity

        Reagent savedReagent = reagentRepository.save(reagent);

        // Log history
        reagentHistoryRepository.save(ReagentHistory.builder()
                .reagent(savedReagent)
                .eventType(ReagentStatus.INSTALLED) // Use enum
                .newStatus(ReagentStatus.INSTALLED)
                .receivedBy(null) // TODO: Get current user ID
                .createdAt(LocalDateTime.now())
                .build());

        return reagentMapper.toDto(savedReagent);
    }

    @Override
    @Transactional
    public ReagentResponseDto updateReagent(UUID instrumentId, UUID reagentId, ReagentPatchDto dto) {
        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> new InstrumentNotFoundException(instrumentId));

        Reagent reagent = reagentRepository.findById(reagentId)
                .orElseThrow(() -> new ReagentNotFoundException(reagentId));

        if (!reagent.getInstrument().getId().equals(instrumentId)) {
            throw new ReagentNotFoundException("Reagent " + reagentId + " not found for instrument " + instrumentId);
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
                    .orElseThrow(() -> new VendorSupplyNotFoundException(dto.getVendorSupplyId()));
            reagent.setVendorId(vendorSupply);
        }

        // Handle status change
        if (dto.getStatus() != null && !dto.getStatus().equals(oldStatus)) {
            reagent.setStatus(dto.getStatus());
            reagentHistoryRepository.save(ReagentHistory.builder()
                    .reagent(reagent)
                    .eventType(dto.getStatus()) // Use enum, assuming status change is the event type
                    .previousStatus(oldStatus)
                    .newStatus(dto.getStatus())
                    .receivedBy(null) // TODO: Get current user ID
                    .createdAt(LocalDateTime.now())
                    .build());
        }

        // Handle manual quantity adjustment
        if (dto.getCurrentQuantity() != null && dto.getCurrentQuantity().compareTo(oldQuantity) != 0) {
            BigDecimal quantityChange = dto.getCurrentQuantity().subtract(oldQuantity);
            reagent.setCurrentQuantity(dto.getCurrentQuantity());
            reagentHistoryRepository.save(ReagentHistory.builder()
                    .reagent(reagent)
                    .eventType(ReagentStatus.INSTALLED) // Placeholder, consider a specific enum for history event types
                    .receivedBy(null) // TODO: Get current user ID
                    .createdAt(LocalDateTime.now())
                    .build());
        }

        Reagent updatedReagent = reagentRepository.save(reagent);
        return reagentMapper.toDto(updatedReagent);
    }

    @Override
    @Transactional
    public void removeReagent(UUID instrumentId, UUID reagentId) {
        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> new InstrumentNotFoundException(instrumentId));

        Reagent reagent = reagentRepository.findById(reagentId)
                .orElseThrow(() -> new ReagentNotFoundException(reagentId));

        if (!reagent.getInstrument().getId().equals(instrumentId)) {
            throw new ReagentNotFoundException("Reagent " + reagentId + " not found for instrument " + instrumentId);
        }

        // Set status to REMOVED (soft delete)
        ReagentStatus oldStatus = reagent.getStatus();
        reagent.setStatus(ReagentStatus.REMOVED);
        reagentRepository.save(reagent);

        // Log history
        reagentHistoryRepository.save(ReagentHistory.builder()
                .reagent(reagent)
                .eventType(ReagentStatus.REMOVED) // Use enum
                .previousStatus(oldStatus)
                .newStatus(ReagentStatus.REMOVED)
                .receivedBy(null) // TODO: Get current user ID
                .createdAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public ReagentResponseDto useReagent(UUID instrumentId, UUID reagentId, ReagentUseDto dto) {
        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> new InstrumentNotFoundException(instrumentId));

        Reagent reagent = reagentRepository.findById(reagentId)
                .orElseThrow(() -> new ReagentNotFoundException(reagentId));

        if (!reagent.getInstrument().getId().equals(instrumentId)) {
            throw new ReagentNotFoundException("Reagent " + reagentId + " not found for instrument " + instrumentId);
        }

        BigDecimal quantityToUse = dto.getQuantityUsed();
        BigDecimal currentQuantity = reagent.getCurrentQuantity();

        if (currentQuantity.compareTo(quantityToUse) < 0) {
            throw new InsufficientReagentException("Insufficient quantity of reagent " + reagentId + ". Available: " + currentQuantity + ", Requested: " + quantityToUse);
        }

        BigDecimal newQuantity = currentQuantity.subtract(quantityToUse);
        reagent.setCurrentQuantity(newQuantity);
        Reagent updatedReagent = reagentRepository.save(reagent);

        // Log history
        reagentHistoryRepository.save(ReagentHistory.builder()
                .reagent(reagent)
                .eventType(ReagentStatus.IN_USE) // Use enum, assuming usage is IN_USE
                .receivedBy(dto.getOperatorId()) // Operator who initiated the usage
                .createdAt(LocalDateTime.now())
                .build());

        // TODO: Implement REAGENT_LOW event publishing if quantity falls below threshold
        // This would involve reading a configuration for the threshold and publishing an event to a message broker.

        return reagentMapper.toDto(updatedReagent);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReagentResponseDto> getReagentsByInstrument(UUID instrumentId, Pageable pageable) {
        instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> new InstrumentNotFoundException(instrumentId));

        Page<Reagent> reagents = reagentRepository.findByInstrumentId(instrumentId, pageable);
        return reagents.map(reagentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ReagentResponseDto getReagentById(UUID instrumentId, UUID reagentId) {
        instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> new InstrumentNotFoundException(instrumentId));

        Reagent reagent = reagentRepository.findById(reagentId)
                .orElseThrow(() -> new ReagentNotFoundException(reagentId));

        if (!reagent.getInstrument().getId().equals(instrumentId)) {
            throw new ReagentNotFoundException("Reagent " + reagentId + " not found for instrument " + instrumentId);
        }
        return reagentMapper.toDto(reagent);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReagentHistoryResponseDto> getReagentHistory(String vendor, LocalDateTime from, LocalDateTime to, Pageable pageable) {
        // TODO: Implement filtering by vendor, from, to
        Page<ReagentHistory> history = reagentHistoryRepository.findAll(pageable);
        return history.map(reagentMapper::toHistoryDto);
    }
}