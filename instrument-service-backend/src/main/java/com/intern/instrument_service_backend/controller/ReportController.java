package com.intern.instrument_service_backend.controller;

import com.intern.instrument_service_backend.dto.responses.DailyRunReportEntryDto;
import com.intern.instrument_service_backend.dto.responses.ReagentConsumptionReportEntryDto;
import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;
import com.intern.instrument_service_backend.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/daily-runs")
    public ResponseEntity<List<DailyRunReportEntryDto>> getDailyRunReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DailyRunReportEntryDto> report = reportService.getDailyRunReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/reagent-consumption")
    public ResponseEntity<List<ReagentConsumptionReportEntryDto>> getReagentConsumptionReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID instrumentId,
            @RequestParam(required = false) ReagentType reagentType) {
        List<ReagentConsumptionReportEntryDto> report = reportService.getReagentConsumptionReport(startDate, endDate, instrumentId, reagentType);
        return ResponseEntity.ok(report);
    }
}
