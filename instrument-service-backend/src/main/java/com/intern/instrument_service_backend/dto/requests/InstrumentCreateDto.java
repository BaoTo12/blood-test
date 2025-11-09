package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.InstrumentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InstrumentCreateDto {
    @NotBlank(message = "Instrument name cannot be blank")
    private String name;

    @NotBlank(message = "Instrument model cannot be blank")
    private String model;

    @NotBlank(message = "Serial number cannot be blank")
    private String serialNumber;

    private String location;

    @NotNull(message = "Instrument status cannot be null")
    private InstrumentStatus status;

    private String metadata;
}
