package com.intern.instrument_service_backend.controller;

import com.intern.instrument_service_backend.dto.requests.ReagentBatchDto;
import com.intern.instrument_service_backend.dto.responses.VendorSupplyResponseDto;
import com.intern.instrument_service_backend.service.ReagentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reagent-batches")
@RequiredArgsConstructor
public class ReagentBatchController {

    private final ReagentService reagentService;

    @PostMapping
    public ResponseEntity<VendorSupplyResponseDto> createReagentBatch(@Valid @NotNull @RequestBody ReagentBatchDto reagentBatchDto) {
        return new ResponseEntity<>(reagentService.createReagentBatch(reagentBatchDto), HttpStatus.CREATED);
    }
}
