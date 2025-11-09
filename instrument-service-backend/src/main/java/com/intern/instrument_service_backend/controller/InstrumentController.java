package com.intern.instrument_service_backend.controller;

import com.intern.instrument_service_backend.dto.requests.InstrumentCreateDto;
import com.intern.instrument_service_backend.dto.responses.InstrumentResponseDto;
import com.intern.instrument_service_backend.dto.requests.InstrumentUpdateDto;
import com.intern.instrument_service_backend.dto.requests.InstrumentModeUpdateDto;
import com.intern.instrument_service_backend.service.InstrumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/instruments")
@RequiredArgsConstructor
public class InstrumentController {

    private final InstrumentService instrumentService;

    @PostMapping
    public ResponseEntity<InstrumentResponseDto> createInstrument(@Valid @RequestBody InstrumentCreateDto dto) {
        InstrumentResponseDto createdInstrument = instrumentService.createInstrument(dto);
        return new ResponseEntity<>(createdInstrument, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InstrumentResponseDto> getInstrumentById(@PathVariable UUID id) {
        InstrumentResponseDto instrument = instrumentService.getInstrumentById(id);
        return ResponseEntity.ok(instrument);
    }

    @GetMapping
    public ResponseEntity<List<InstrumentResponseDto>> getAllInstruments() {
        List<InstrumentResponseDto> instruments = instrumentService.getAllInstruments();
        return ResponseEntity.ok(instruments);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<InstrumentResponseDto> updateInstrument(@PathVariable UUID id, @Valid @RequestBody InstrumentUpdateDto dto) {
        InstrumentResponseDto updatedInstrument = instrumentService.updateInstrument(id, dto);
        return ResponseEntity.ok(updatedInstrument);
    }

    @PatchMapping("/{id}/mode")
    public ResponseEntity<InstrumentResponseDto> changeInstrumentMode(@PathVariable UUID id, @Valid @RequestBody InstrumentModeUpdateDto dto) {
        InstrumentResponseDto updatedInstrument = instrumentService.changeInstrumentMode(id, dto);
        return ResponseEntity.ok(updatedInstrument);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInstrument(@PathVariable UUID id) {
        instrumentService.deleteInstrument(id);
        return ResponseEntity.noContent().build();
    }
}
