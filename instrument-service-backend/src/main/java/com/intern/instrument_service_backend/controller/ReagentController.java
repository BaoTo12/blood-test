package com.intern.instrument_service_backend.controller;

import com.intern.instrument_service_backend.dto.requests.ReagentInstallationCreateDto;
import com.intern.instrument_service_backend.dto.responses.ReagentInstallationResponseDto;
import com.intern.instrument_service_backend.service.ReagentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reagents")
@RequiredArgsConstructor
public class ReagentController {

    private final ReagentService reagentService;

    @PostMapping("/{instrumentId}/install")
    public ResponseEntity<ReagentInstallationResponseDto> installReagent
            (@PathVariable UUID instrumentId, @Valid @RequestBody ReagentInstallationCreateDto dto) {
        ReagentInstallationResponseDto installedReagent = reagentService.installReagent(instrumentId, dto);
        return new ResponseEntity<>(installedReagent, HttpStatus.CREATED);
    }

}