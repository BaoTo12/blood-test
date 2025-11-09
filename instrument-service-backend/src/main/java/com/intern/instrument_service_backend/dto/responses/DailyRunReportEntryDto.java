package com.intern.instrument_service_backend.dto.responses;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
public class DailyRunReportEntryDto {
    private LocalDate date;
    private Long totalRuns = 0L;
    private Long completedRuns = 0L;
    private Long failedRuns = 0L;
    private Long inProgressRuns = 0L;
}
