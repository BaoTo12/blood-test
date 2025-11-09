package com.intern.instrument_service_backend.controller;

import com.intern.instrument_service_backend.dto.ReagentCreateDto;
import com.intern.instrument_service_backend.dto.ReagentResponseDto;
import com.intern.instrument_service_backend.service.ReagentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Tag(name = "Reagents", description = "Reagent management APIs")
public class ReagentController extends ApiV1Controller {

    private final ReagentService reagentService;

    @Operation(summary = "Create a new reagent for an instrument")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Reagent created"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "Instrument not found")
    })
    @PostMapping("/instruments/{id}/reagents")
    public ResponseEntity<ReagentResponseDto> createReagent(
            @PathVariable("id") UUID instrumentId,
            @Valid @RequestBody ReagentCreateDto reagentCreateDto) {
        ReagentResponseDto createdReagent = reagentService.createReagent(instrumentId, reagentCreateDto);
        return new ResponseEntity<>(createdReagent, HttpStatus.CREATED);
    }

    @Operation(summary = "Get all reagents for an instrument")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "404", description = "Instrument not found")
    })
    @GetMapping("/instruments/{id}/reagents")
    public ResponseEntity<List<ReagentResponseDto>> getAllReagentsByInstrumentId(@PathVariable("id") UUID instrumentId) {
        List<ReagentResponseDto> reagents = reagentService.getAllReagentsByInstrumentId(instrumentId);
        return ResponseEntity.ok(reagents);
    }

    @Operation(summary = "Get a reagent by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "404", description = "Reagent not found")
    })
    @GetMapping("/reagents/{reagentId}")
    public ResponseEntity<ReagentResponseDto> getReagentById(@PathVariable UUID reagentId) {
        ReagentResponseDto reagent = reagentService.getReagentById(reagentId);
        return ResponseEntity.ok(reagent);
    }

    @Operation(summary = "Delete a reagent by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Reagent deleted"),
            @ApiResponse(responseCode = "404", description = "Reagent not found")
    })
    @DeleteMapping("/reagents/{reagentId}")
    public ResponseEntity<Void> deleteReagent(@PathVariable UUID reagentId) {
        reagentService.deleteReagent(reagentId);
        return ResponseEntity.noContent().build();
    }
}
