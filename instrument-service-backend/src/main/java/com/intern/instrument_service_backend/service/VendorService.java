package com.intern.instrument_service_backend.service;

import com.intern.instrument_service_backend.entity.Vendor;

import java.util.List;
import java.util.UUID;

public interface VendorService {
    Vendor findVendorById(UUID id);

    List<Vendor> getAllVendors();

}