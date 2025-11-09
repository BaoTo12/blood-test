package com.intern.instrument_service_backend.service.impl;

import com.intern.instrument_service_backend.dto.requests.VendorSupplyCreateDto;
import com.intern.instrument_service_backend.dto.responses.VendorSupplyResponseDto;
import com.intern.instrument_service_backend.entity.Vendor;
import com.intern.instrument_service_backend.entity.VendorSupply;
import com.intern.instrument_service_backend.exception.AppException;
import com.intern.instrument_service_backend.exception.ErrorCode;
import com.intern.instrument_service_backend.mapper.VendorSupplyMapper;
import com.intern.instrument_service_backend.repository.VendorRepository;
import com.intern.instrument_service_backend.repository.VendorSupplyRepository;
import com.intern.instrument_service_backend.service.VendorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VendorServiceImpl implements VendorService {

    private final VendorRepository vendorRepository;
    private final VendorSupplyRepository vendorSupplyRepository;
    private final VendorSupplyMapper vendorSupplyMapper;

@Service
@RequiredArgsConstructor
public class VendorServiceImpl implements VendorService {

    private final VendorRepository vendorRepository;

    @Override
    @Transactional
    public VendorSupplyResponseDto createVendorSupply(VendorSupplyCreateDto dto) {
        // 1. Validate vendor existence
        vendorRepository.findById(dto.getVendorId())
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND, "Vendor not found with ID: " + dto.getVendorId()));

        // 2. Map DTO to entity
        VendorSupply vendorSupply = vendorSupplyMapper.toEntity(dto);
        vendorSupply.setStatus("RECEIVED"); // Default status

        // 3. Save vendor supply
        vendorSupply = vendorSupplyRepository.save(vendorSupply);

        // 4. Log event (placeholder for now)
        // TODO: Log a VendorSupplyCreated event, possibly using InstrumentEvent or a new VendorSupplyEvent table

        return vendorSupplyMapper.toDto(vendorSupply);
    }

    @Override
    public Vendor findVendorById(UUID id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ENTITY_NOT_FOUND,"Vendor not found with ID: " + id));
    }

    @Override
    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }
}
