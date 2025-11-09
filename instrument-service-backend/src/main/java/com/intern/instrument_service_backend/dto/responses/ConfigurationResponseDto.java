package com.intern.instrument_service_backend.dto.responses;

import com.intern.instrument_service_backend.entity.status.ConfigScope;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ConfigurationResponseDto {
    private String key;
    private ConfigScope scope;
    private String instrumentModel;
    private String value; // JSONB as String
    private Long version;
    private Boolean isActive;
    private UUID updatedBy;
    private LocalDateTime updatedAt;
    private LocalDateTime createdAt;
}
