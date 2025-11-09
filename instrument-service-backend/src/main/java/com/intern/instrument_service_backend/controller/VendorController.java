package com.intern.instrument_service_backend.controller;

import com.intern.instrument_service_backend.dto.requests.VendorSupplyCreateDto;
import com.intern.instrument_service_backend.dto.responses.VendorSupplyResponseDto;
import com.intern.instrument_service_backend.service.VendorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vendor-supplies")
@RequiredArgsConstructor
public class VendorController {

    private final VendorService vendorService;

    @PostMapping
    public ResponseEntity<VendorSupplyResponseDto> createVendorSupply(@Valid @RequestBody VendorSupplyCreateDto dto) {
        VendorSupplyResponseDto createdVendorSupply = vendorService.createVendorSupply(dto);
        return new ResponseEntity<>(createdVendorSupply, HttpStatus.CREATED);
    }
}
