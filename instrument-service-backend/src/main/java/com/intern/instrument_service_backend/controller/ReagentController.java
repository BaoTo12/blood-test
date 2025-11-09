package com.intern.instrument_service_backend.controller;

import com.intern.instrument_service_backend.dto.requests.ReagentCreateDto;
import com.intern.instrument_service_backend.dto.requests.ReagentPatchDto;
import com.intern.instrument_service_backend.dto.requests.ReagentUseDto;
import com.intern.instrument_service_backend.dto.requests.ReagentInstallationCreateDto;
import com.intern.instrument_service_backend.dto.responses.ReagentHistoryResponseDto;
import com.intern.instrument_service_backend.dto.responses.ReagentResponseDto;
import com.intern.instrument_service_backend.dto.responses.ReagentInstallationResponseDto;
import com.intern.instrument_service_backend.service.ReagentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/instruments/{instrumentId}/reagents")
@RequiredArgsConstructor
public class ReagentController {

    private final ReagentService reagentService;

    @PostMapping
    public ResponseEntity<ReagentResponseDto> createReagent(@PathVariable UUID instrumentId, @Valid @RequestBody ReagentCreateDto dto) {
        ReagentResponseDto createdReagent = reagentService.createReagent(instrumentId, dto);
        return new ResponseEntity<>(createdReagent, HttpStatus.CREATED);
    }

    @PatchMapping("/{reagentId}")
    public ResponseEntity<ReagentResponseDto> updateReagent(@PathVariable UUID instrumentId, @PathVariable UUID reagentId, @Valid @RequestBody ReagentPatchDto dto) {
        ReagentResponseDto updatedReagent = reagentService.updateReagent(instrumentId, reagentId, dto);
        return ResponseEntity.ok(updatedReagent);
    }

    @DeleteMapping("/{reagentId}")
    public ResponseEntity<Void> removeReagent(@PathVariable UUID instrumentId, @PathVariable UUID reagentId) {
        reagentService.removeReagent(instrumentId, reagentId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{reagentId}/use")
    public ResponseEntity<ReagentResponseDto> useReagent(@PathVariable UUID instrumentId, @PathVariable UUID reagentId, @Valid @RequestBody ReagentUseDto dto) {
        ReagentResponseDto updatedReagent = reagentService.useReagent(instrumentId, reagentId, dto);
        return ResponseEntity.ok(updatedReagent);
    }

    @PostMapping("/install")
    public ResponseEntity<ReagentInstallationResponseDto> installReagent(@PathVariable UUID instrumentId, @Valid @RequestBody ReagentInstallationCreateDto dto) {
        ReagentInstallationResponseDto installedReagent = reagentService.installReagent(instrumentId, dto);
        return new ResponseEntity<>(installedReagent, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<ReagentResponseDto>> getReagentsByInstrument(@PathVariable UUID instrumentId, Pageable pageable) {
        Page<ReagentResponseDto> reagents = reagentService.getReagentsByInstrument(instrumentId, pageable);
        return ResponseEntity.ok(reagents);
    }

    @GetMapping("/{reagentId}")
    public ResponseEntity<ReagentResponseDto> getReagentById(@PathVariable UUID instrumentId, @PathVariable UUID reagentId) {
        ReagentResponseDto reagent = reagentService.getReagentById(instrumentId, reagentId);
        return ResponseEntity.ok(reagent);
    }

    @GetMapping("/history")
    public ResponseEntity<Page<ReagentHistoryResponseDto>> getReagentHistory(@RequestParam(required = false) String vendor, @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) LocalDateTime from, @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) LocalDateTime to, Pageable pageable) {
        Page<ReagentHistoryResponseDto> history = reagentService.getReagentHistory(vendor, from, to, pageable);
        return ResponseEntity.ok(history);
    }
}