package com.intern.instrument_service_backend.dto.requests;

import com.intern.instrument_service_backend.entity.commonEnum.ConfigScope;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class ConfigurationUpdateDto {
    private String value; // JSON string

    private Boolean isActive;

    @NotNull(message = "Updated by user ID cannot be null")
    private UUID updatedBy;
}
