package com.intern.instrument_service_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReagentResponseDto(
    UUID id,
    UUID instrumentId,
    String reagentType,
    String lotNumber,
    LocalDate expiryDate,
    BigDecimal quantity,
    String unit,
    String vendorName,
    String vendorId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
