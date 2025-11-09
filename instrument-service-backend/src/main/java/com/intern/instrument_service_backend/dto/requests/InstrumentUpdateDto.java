package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.InstrumentStatus;
import lombok.Data;

@Data
public class InstrumentUpdateDto {
    private String name;
    private String model;
    private String serialNumber;
    private String location;
    private InstrumentStatus status;
    private String metadata;
}
