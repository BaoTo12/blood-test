package com.intern.instrument_service_backend.repository;

import com.intern.instrument_service_backend.entity.ReagentUsage;
import com.intern.instrument_service_backend.entity.commonEnum.ReagentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReagentUsageRepository extends JpaRepository<ReagentUsage, UUID> {

//    @Query("SELECT DATE(ru.usedAt), ru.instrumentId, i.name, rb.reagentType, SUM(ru.quantityUsed), ru.unit " +
//           "FROM ReagentUsage ru JOIN Instrument i ON ru.instrumentId = i.id JOIN ReagentInstallation ri ON ru.installationId = ri.id JOIN ReagentBatch rb ON ri.batchId = rb.id " +
//           "WHERE ru.usedAt BETWEEN :startDateTime AND :endDateTime " +
//           "AND (:instrumentId IS NULL OR ru.instrumentId = :instrumentId) " +
//           "AND (:reagentType IS NULL OR rb.reagentType = :reagentType) " +
//           "GROUP BY DATE(ru.usedAt), ru.instrumentId, i.name, rb.reagentType, ru.unit " +
//           "ORDER BY DATE(ru.usedAt), i.name, rb.reagentType")
//    List<Object[]> findReagentConsumptionSummary(
//            @Param("startDateTime") LocalDateTime startDateTime,
//            @Param("endDateTime") LocalDateTime endDateTime,
//            @Param("instrumentId") UUID instrumentId,
//            @Param("reagentType") ReagentType reagentType);
}
