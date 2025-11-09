package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.ConfigScope;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class ConfigurationCreateDto {
    @NotBlank(message = "Configuration key cannot be blank")
    private String key;

    @NotNull(message = "Configuration scope cannot be null")
    private ConfigScope scope;

    private String instrumentModel; // Required if scope is SPECIFIC

    @NotBlank(message = "Configuration value cannot be blank")
    private String value; // JSON string

    @NotNull(message = "Updated by user ID cannot be null")
    private UUID updatedBy;
}
