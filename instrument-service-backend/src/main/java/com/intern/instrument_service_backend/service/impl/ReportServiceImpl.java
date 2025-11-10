package com.intern.instrument_service_backend.service.impl;

import com.intern.instrument_service_backend.dto.responses.DailyRunReportEntryDto;
import com.intern.instrument_service_backend.dto.responses.ReagentConsumptionReportEntryDto;
import com.intern.instrument_service_backend.entity.TestRun;
import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;
import com.intern.instrument_service_backend.entity.commonEnum.RunStatus;
import com.intern.instrument_service_backend.repository.InstrumentRepository;
import com.intern.instrument_service_backend.repository.ReagentUsageRepository;
import com.intern.instrument_service_backend.repository.TestRunRepository;
import com.intern.instrument_service_backend.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final TestRunRepository testRunRepository;
    private final ReagentUsageRepository reagentUsageRepository;
    private final InstrumentRepository instrumentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<DailyRunReportEntryDto> getDailyRunReport(LocalDate startDate, LocalDate endDate) {
        log.info("Generating daily run report from {} to {}", startDate, endDate);

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        List<TestRun> testRuns = testRunRepository.findByStartedAtBetween(startDateTime, endDateTime);

        return testRuns.stream()
                .collect(Collectors.groupingBy(
                        testRun -> testRun.getStartedAt().toLocalDate(),
                        Collectors.reducing(
                                new DailyRunReportEntryDto(),
                                testRun -> {
                                    DailyRunReportEntryDto dto = new DailyRunReportEntryDto();
                                    dto.setDate(testRun.getStartedAt().toLocalDate());
                                    dto.setTotalRuns(1L);
                                    if (testRun.getStatus() == RunStatus.COMPLETED) {
                                        dto.setCompletedRuns(1L);
                                    } else if (testRun.getStatus() == RunStatus.FAILED || testRun.getStatus() == RunStatus.CANCELLED) {
                                        dto.setFailedRuns(1L);
                                    } else if (testRun.getStatus() == RunStatus.RUNNING || testRun.getStatus() == RunStatus.PENDING) {
                                        dto.setInProgressRuns(1L);
                                    }
                                    return dto;
                                },
                                (dto1, dto2) -> {
                                    dto1.setTotalRuns(dto1.getTotalRuns() + dto2.getTotalRuns());
                                    dto1.setCompletedRuns(dto1.getCompletedRuns() + dto2.getCompletedRuns());
                                    dto1.setFailedRuns(dto1.getFailedRuns() + dto2.getFailedRuns());
                                    dto1.setInProgressRuns(dto1.getInProgressRuns() + dto2.getInProgressRuns());
                                    return dto1;
                                }
                        )
                ))
                .values().stream()
                .sorted((d1, d2) -> d1.getDate().compareTo(d2.getDate()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReagentConsumptionReportEntryDto> getReagentConsumptionReport(LocalDate startDate, LocalDate endDate, UUID instrumentId, ReagentType reagentType) {
//        log.info("Generating reagent consumption report from {} to {} for instrument {} and reagent type {}", startDate, endDate, instrumentId, reagentType);
//
//        LocalDateTime startDateTime = startDate.atStartOfDay();
//        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
//
//        // This query needs to be more sophisticated, potentially involving custom repository methods or native queries
//        // For simplicity, I'll fetch all usage and filter in memory, which is not efficient for large datasets
//        // A proper implementation would use JPA specifications or custom queries to filter at the DB level
//        List<Object[]> results = reagentUsageRepository.findReagentConsumptionSummary(startDateTime, endDateTime, instrumentId, reagentType);
//
//        return results.stream().map(row -> {
//            ReagentConsumptionReportEntryDto dto = new ReagentConsumptionReportEntryDto();
//            dto.setDate((LocalDate) row[0]);
//            dto.setInstrumentId((UUID) row[1]);
//            dto.setInstrumentName((String) row[2]);
//            dto.setReagentType((ReagentType) row[3]);
//            dto.setTotalQuantityConsumed((Double) row[4]);
//            dto.setUnit((String) row[5]);
//            return dto;
//        }).collect(Collectors.toList());
        return null;
    }
}
