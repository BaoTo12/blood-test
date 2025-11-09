package com.intern.instrument_service_backend.service;

import com.intern.instrument_service_backend.dto.requests.VendorSupplyCreateDto;
import com.intern.instrument_service_backend.dto.responses.VendorSupplyResponseDto;
import com.intern.instrument_service_backend.entity.Vendor;

import java.util.List;
import java.util.UUID;

public interface VendorService {
    VendorSupplyResponseDto createVendorSupply(VendorSupplyCreateDto dto);

    Vendor findVendorById(UUID id);

    List<Vendor> getAllVendors();

}