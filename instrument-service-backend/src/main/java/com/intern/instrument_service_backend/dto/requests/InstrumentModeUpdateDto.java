package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.InstrumentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InstrumentModeUpdateDto {
    @NotNull(message = "New instrument status cannot be null")
    private InstrumentStatus newStatus;

    private String reason; // Required when transitioning to MAINTENANCE

    private Boolean qcPassed; // Required when transitioning to READY
}
