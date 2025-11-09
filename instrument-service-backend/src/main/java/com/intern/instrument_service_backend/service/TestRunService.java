package com.intern.instrument_service_backend.service;

import com.intern.instrument_service_backend.dto.requests.RawResultCreateDto;
import com.intern.instrument_service_backend.dto.requests.TestRunCreateDto;
import com.intern.instrument_service_backend.dto.requests.TestRunEndDto;
import com.intern.instrument_service_backend.dto.responses.RawResultResponseDto;
import com.intern.instrument_service_backend.dto.responses.TestRunResponseDto;

import java.util.UUID;

public interface TestRunService {
    TestRunResponseDto startTestRun(TestRunCreateDto dto);
    RawResultResponseDto processSample(UUID runId, RawResultCreateDto dto);
    TestRunResponseDto endTestRun(UUID runId, TestRunEndDto dto);
}
