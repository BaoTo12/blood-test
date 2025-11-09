package com.intern.instrument_service_backend.service;

import com.intern.instrument_service_backend.dto.responses.DailyRunReportEntryDto;
import com.intern.instrument_service_backend.dto.responses.ReagentConsumptionReportEntryDto;
import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ReportService {
    List<DailyRunReportEntryDto> getDailyRunReport(LocalDate startDate, LocalDate endDate);
    List<ReagentConsumptionReportEntryDto> getReagentConsumptionReport(LocalDate startDate, LocalDate endDate, UUID instrumentId, ReagentType reagentType);
}
