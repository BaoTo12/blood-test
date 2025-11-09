package com.intern.instrument_service_backend.exception;

import java.util.UUID;

public class VendorSupplyNotFoundException extends RuntimeException {
    public VendorSupplyNotFoundException(UUID id) {
        super("VendorSupply with ID " + id + " not found.");
    }
}
