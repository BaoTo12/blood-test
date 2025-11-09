package com.intern.instrument_service_backend.controller;

import com.intern.instrument_service_backend.dto.requests.ReagentBatchCreateDto;
import com.intern.instrument_service_backend.dto.responses.ReagentBatchResponseDto;
import com.intern.instrument_service_backend.service.ReagentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vendor-supplies/{vendorSupplyId}/reagent-batches")
@RequiredArgsConstructor
public class ReagentBatchController {

    private final ReagentService reagentService;

    @PostMapping
    public ResponseEntity<ReagentBatchResponseDto> createReagentBatch(
            @PathVariable UUID vendorSupplyId,
            @Valid @RequestBody ReagentBatchCreateDto dto) {
        ReagentBatchResponseDto createdReagentBatch = reagentService.createReagentBatch(vendorSupplyId, dto);
        return new ResponseEntity<>(createdReagentBatch, HttpStatus.CREATED);
    }
}
