package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class TestRunCreateDto {
    @NotNull(message = "Instrument ID cannot be null")
    private UUID instrumentId;

    @NotNull(message = "Operator ID cannot be null")
    private UUID operatorId;

    @NotNull(message = "reagentType must not be null")
    private ReagentType reagentType;

    @Valid
    @NotNull(message = "Test orders list cannot be null")
    @Size(min = 1, message = "At least one test order is required")
    private List<TestRunOrderCreateDto> testOrders;

    private Integer estimatedSamples;

    private String notes;
}
