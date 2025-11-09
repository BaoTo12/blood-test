package com.intern.instrument_service_backend.dto.responses;

import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
public class ReagentConsumptionReportEntryDto {
    private LocalDate date;
    private UUID instrumentId;
    private String instrumentName;
    private ReagentType reagentType;
    private Double totalQuantityConsumed;
    private String unit;
}
