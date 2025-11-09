package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.RunStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TestRunEndDto {
    @NotNull(message = "Final run status cannot be null")
    private RunStatus finalStatus;

    private String notes; // Reason for failure, or general notes
}
