package com.intern.instrument_service_backend.service.impl;

import com.intern.instrument_service_backend.dto.requests.ReagentBatchDto;
import com.intern.instrument_service_backend.dto.requests.ReagentInstallationCreateDto;
import com.intern.instrument_service_backend.dto.responses.ReagentInstallationResponseDto;
import com.intern.instrument_service_backend.dto.responses.VendorSupplyResponseDto;
import com.intern.instrument_service_backend.entity.*;
import com.intern.instrument_service_backend.entity.commonEnum.ReagentStatus;
import com.intern.instrument_service_backend.entity.commonEnum.VendorSupplyStatus;
import com.intern.instrument_service_backend.exception.AppException;
import com.intern.instrument_service_backend.exception.ErrorCode;
import com.intern.instrument_service_backend.mapper.ReagentInstallationMapper;
import com.intern.instrument_service_backend.mapper.VendorSupplyMapper;
import com.intern.instrument_service_backend.repository.*;
import com.intern.instrument_service_backend.service.ReagentService;
import com.intern.instrument_service_backend.service.VendorService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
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

    VendorService vendorService;
    VendorSupplyRepository vendorSupplyRepository;
    ReagentBatchRepository reagentBatchRepository;
    VendorSupplyMapper vendorSupplyMapper;
    InstrumentEventRepository instrumentEventRepository;
    InstrumentRepository instrumentRepository;
    ReagentInstallationMapper reagentInstallationMapper;
    ReagentInstallationRepository reagentInstallationRepository;
    ReagentHistoryRepository reagentHistoryRepository;

    @Override
    @Transactional
    public VendorSupplyResponseDto createReagentBatch(ReagentBatchDto reagentBatchDto) {

        Vendor vendor = vendorService.findVendorById(reagentBatchDto.getVendorId());
        log.info("Found vendor: {}", vendor);

        ReagentBatch reagentBatch = ReagentBatch.builder()
                .reagentType(reagentBatchDto.getReagentType())
                .lotNumber("Lot Number")
                .expiryDate(reagentBatchDto.getExpiryDate())
                .totalQuantity(reagentBatchDto.getTotalQuantity())
                .remainingQuantity(reagentBatchDto.getTotalQuantity())
                .unit(reagentBatchDto.getUnit())
                .build();
        reagentBatch = reagentBatchRepository.save(reagentBatch);
        log.info("Create reagent Batch: {}", reagentBatch);

        VendorSupply vendorSupply = VendorSupply.builder()
                .vendor(vendor)
                .reagentBatch(reagentBatch)
                .poNumber("Po Number")
                .orderDate(reagentBatchDto.getOrderDate() != null ? reagentBatchDto.getOrderDate() : LocalDate.now())
                .receiptDate(reagentBatchDto.getReceiptDate())
                .quantityReceived(reagentBatchDto.getTotalQuantity()) // ? consider to delete this in vendor_supplies table
                .notes(reagentBatchDto.getNotes())
                .status(VendorSupplyStatus.PENDING)
                .receivedBy(UUID.fromString("00000000-0000-0000-0000-000000000001"))
                .build();
        vendorSupply = vendorSupplyRepository.save(vendorSupply);
        log.info("Create vendor supply: {}", vendorSupply);

        return vendorSupplyMapper.toVendorSupplyResponseDto(vendorSupply);
    }

    @Override
    @Transactional
    public ReagentInstallationResponseDto installReagent(UUID instrumentId, ReagentInstallationCreateDto dto) {
        //  Validate instrument existence
        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with ID: " + instrumentId));

        //  Validate reagent batch existence
        ReagentBatch reagentBatch = reagentBatchRepository.findById(dto.getReagentBatchId())
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent Batch not found with ID: " + dto.getReagentBatchId()));

        //  Validations: expiry_date > today, installed_quantity <= batch.remaining_quantity
        if (reagentBatch.getExpiryDate().isBefore(LocalDate.now())) {
            throw new AppException(ErrorCode.INVALID_REAGENT_EXPIRY_DATE, "Cannot install an expired reagent batch.");
        }

        if (dto.getInstalledQuantity().compareTo(reagentBatch.getRemainingQuantity()) > 0) {
            throw new AppException(ErrorCode.INSUFFICIENT_REAGENT_QUANTITY, "Installed quantity exceeds remaining quantity in the batch.");
        }

        //  Create ReagentInstallation
        ReagentInstallation reagentInstallation = reagentInstallationMapper.toEntity(dto);
        reagentInstallation.setInstrument(instrument);
        reagentInstallation.setReagentBatch(reagentBatch);
        reagentInstallation.setStatus(ReagentStatus.INSTALLED);
        reagentInstallation.setCurrentQuantity(dto.getInstalledQuantity());
        reagentInstallation.setInstalledAt(LocalDateTime.now());
        reagentInstallation = reagentInstallationRepository.save(reagentInstallation);

        //  Update reagent_batches.remaining_quantity
        reagentBatch.setRemainingQuantity(reagentBatch.getRemainingQuantity().subtract(dto.getInstalledQuantity()));
        reagentBatchRepository.save(reagentBatch);

        //  Insert into reagent_history
        // TODO: Implement logging to reagent_history table
        ReagentHistory reagentHistory = ReagentHistory.builder()
                .installation(reagentInstallation)
                .previousStatus(null)
                .newStatus(ReagentStatus.INSTALLED)
                .operatorId(dto.getOperatorId())
                .build();
        reagentHistory = reagentHistoryRepository.save(reagentHistory);
        log.info("Saved ReagentHistory: {}", reagentHistory);
        // TODO: Publish event to message broker

        return reagentInstallationMapper.toDto(reagentInstallation);
    }

}
