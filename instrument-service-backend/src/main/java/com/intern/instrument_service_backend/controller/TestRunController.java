package com.intern.instrument_service_backend.controller;

import com.intern.instrument_service_backend.dto.requests.RawResultCreateDto;
import com.intern.instrument_service_backend.dto.requests.TestRunCreateDto;
import com.intern.instrument_service_backend.dto.requests.TestRunEndDto;
import com.intern.instrument_service_backend.dto.responses.RawResultResponseDto;
import com.intern.instrument_service_backend.dto.responses.TestRunResponseDto;
import com.intern.instrument_service_backend.service.TestRunService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/test-runs")
@RequiredArgsConstructor
public class TestRunController {

    private final TestRunService testRunService;

    @PostMapping("/start")
    public ResponseEntity<TestRunResponseDto> startTestRun(@Valid @RequestBody TestRunCreateDto dto) {
        TestRunResponseDto testRunResponse = testRunService.startTestRun(dto);
        return new ResponseEntity<>(testRunResponse, HttpStatus.CREATED);
    }

    @PostMapping("/{runId}/process-sample")
    public ResponseEntity<RawResultResponseDto> processSample(@PathVariable UUID runId, @Valid @RequestBody RawResultCreateDto dto) {
        RawResultResponseDto rawResultResponse = testRunService.processSample(runId, dto);
        return new ResponseEntity<>(rawResultResponse, HttpStatus.CREATED);
    }

    @PostMapping("/{runId}/end")
    public ResponseEntity<TestRunResponseDto> endTestRun(@PathVariable UUID runId, @Valid @RequestBody TestRunEndDto dto) {
        TestRunResponseDto testRunResponse = testRunService.endTestRun(runId, dto);
        return ResponseEntity.ok(testRunResponse);
    }
}



