package com.intern.instrument_service_backend.service.impl;

import com.intern.instrument_service_backend.dto.requests.ReagentBatchDto;
import com.intern.instrument_service_backend.dto.requests.ReagentInstallationCreateDto;
import com.intern.instrument_service_backend.dto.responses.ReagentInstallationResponseDto;
import com.intern.instrument_service_backend.dto.responses.VendorSupplyResponseDto;
import com.intern.instrument_service_backend.entity.ReagentBatch;
import com.intern.instrument_service_backend.entity.Vendor;
import com.intern.instrument_service_backend.entity.VendorSupply;
import com.intern.instrument_service_backend.entity.commonEnum.VendorSupplyStatus;
import com.intern.instrument_service_backend.mapper.VendorSupplyMapper;
import com.intern.instrument_service_backend.repository.ReagentBatchRepository;
import com.intern.instrument_service_backend.repository.VendorSupplyRepository;
import com.intern.instrument_service_backend.service.ReagentService;
import com.intern.instrument_service_backend.service.VendorService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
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


    @Override
    @Transactional
    public VendorSupplyResponseDto createReagentBatch(ReagentBatchDto reagentBatchDto) {

        Vendor vendor = vendorService.findVendorById(reagentBatchDto.getVendorId());

        ReagentBatch reagentBatch = ReagentBatch.builder()
                .reagentType(reagentBatchDto.getReagentType())
                .lotNumber("Lot Number")
                .expiryDate(reagentBatchDto.getExpiryDate())
                .totalQuantity(reagentBatchDto.getTotalQuantity())
                .remainingQuantity(reagentBatchDto.getTotalQuantity())
                .unit(reagentBatchDto.getUnit())
                .build();

        reagentBatch = reagentBatchRepository.save(reagentBatch);

        VendorSupply vendorSupply = VendorSupply.builder()
                .vendor(vendor)
                .reagentBatch(reagentBatch)
                .poNumber("Po Number")
                .orderDate(reagentBatchDto.getOrderDate() != null ? reagentBatchDto.getOrderDate() : LocalDate.now())
                .receiptDate(reagentBatchDto.getReceiptDate())
                .notes(reagentBatchDto.getNotes())
                .status(VendorSupplyStatus.PENDING)
                .build();

        vendorSupply = vendorSupplyRepository.save(vendorSupply);

        return vendorSupplyMapper.toVendorSupplyResponseDto(vendorSupply);
    }

    @Override
    @Transactional
    public ReagentInstallationResponseDto installReagent(UUID instrumentId, ReagentInstallationCreateDto dto) {
//        // 1. Validate instrument existence
//        Instrument instrument = instrumentRepository.findById(instrumentId)
//                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with ID: " + instrumentId));
//
//        // 2. Validate reagent batch existence
//        ReagentBatch reagentBatch = reagentBatchRepository.findById(dto.getBatchId())
//                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Reagent Batch not found with ID: " + dto.getBatchId()));
//
//        // 3. Validations: expiry_date > today, installed_quantity <= batch.remaining_quantity
//        if (reagentBatch.getExpiryDate().isBefore(LocalDate.now())) {
//            throw new AppException(ErrorCode.INVALID_REAGENT_EXPIRY_DATE, "Cannot install an expired reagent batch.");
//        }
//        if (dto.getInstalledQuantity() > reagentBatch.getRemainingQuantity()) {
//            throw new AppException(ErrorCode.INSUFFICIENT_REAGENT_QUANTITY, "Installed quantity exceeds remaining quantity in the batch.");
//        }
//
//        // 4. Create ReagentInstallation
//        ReagentInstallation reagentInstallation = reagentInstallationMapper.toEntity(dto);
//        reagentInstallation.setId(instrumentId);
//        reagentInstallation.setStatus(ReagentStatus.INSTALLED);
//        reagentInstallation.setCurrentQuantity(dto.getInstalledQuantity()); // Initially current quantity is installed quantity
//        reagentInstallation.setInstalledAt(LocalDateTime.now());
//        reagentInstallation = reagentInstallationRepository.save(reagentInstallation);
//
//        // 5. Update reagent_batches.remaining_quantity
//        reagentBatch.setRemainingQuantity(reagentBatch.getRemainingQuantity() - dto.getInstalledQuantity());
//        reagentBatchRepository.save(reagentBatch);
//
//        // 6. Insert into reagent_history
//        // TODO: Implement logging to reagent_history table
//
//        // 7. Log an appropriate event in instrument_events
//        try {
//            InstrumentEvent instrumentEvent = new InstrumentEvent();
//            instrumentEvent.setId(instrumentId);
//            instrumentEvent.setPreviousStatus(instrument.getStatus()); // Current instrument status
//            instrumentEvent.setNewStatus(instrument.getStatus()); // Status doesn't change on installation
//            instrumentEvent.setReason("Reagent installed");
//            instrumentEvent.setActor(dto.getOperatorId());
//            instrumentEvent.setCreatedAt(LocalDateTime.now());
//
//            String payload = objectMapper.writeValueAsString(
//                    new InstrumentEventPayload(
//                            "REAGENT_INSTALLED",
//                            instrumentId,
//                            instrument.getName(),
//                            instrument.getModel(),
//                            instrument.getSerialNumber(),
//                            instrument.getLocation(),
//                            instrument.getStatus().name()
//                    )
//            );
//            instrumentEvent.setPayload(payload);
//            instrumentEventRepository.save(instrumentEvent);
//            log.info("InstrumentEvent 'REAGENT_INSTALLED' logged for instrument ID: {}", instrumentId);
//        } catch (Exception e) {
//            log.error("Failed to log REAGENT_INSTALLED event for instrument ID: {}", instrumentId, e);
//        }
//
//        // TODO: Publish event to message broker
//
//        return reagentInstallationMapper.toDto(reagentInstallation);


        return null;
    }

}
