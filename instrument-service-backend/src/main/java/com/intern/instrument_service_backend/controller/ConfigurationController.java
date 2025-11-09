package com.intern.instrument_service_backend.controller;

import com.intern.instrument_service_backend.dto.requests.ConfigurationCreateDto;
import com.intern.instrument_service_backend.dto.requests.ConfigurationUpdateDto;
import com.intern.instrument_service_backend.dto.responses.ConfigurationResponseDto;
import com.intern.instrument_service_backend.entity.commonEnum.ConfigScope;
import com.intern.instrument_service_backend.service.ConfigurationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/configurations")
@RequiredArgsConstructor
public class ConfigurationController {

    private final ConfigurationService configurationService;

    @PostMapping
    public ResponseEntity<ConfigurationResponseDto> createConfiguration(@Valid @RequestBody ConfigurationCreateDto dto) {
        ConfigurationResponseDto createdConfig = configurationService.createConfiguration(dto);
        return new ResponseEntity<>(createdConfig, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ConfigurationResponseDto>> getAllConfigurations() {
        List<ConfigurationResponseDto> configurations = configurationService.getAllConfigurations();
        return ResponseEntity.ok(configurations);
    }

    @GetMapping("/{key}")
    public ResponseEntity<ConfigurationResponseDto> getConfiguration(
            @PathVariable String key,
            @RequestParam(required = false) ConfigScope scope,
            @RequestParam(required = false) String instrumentModel) {
        ConfigurationResponseDto configuration = configurationService.getConfiguration(key, scope, instrumentModel);
        return ResponseEntity.ok(configuration);
    }

    @PatchMapping("/{key}")
    public ResponseEntity<ConfigurationResponseDto> updateConfiguration(
            @PathVariable String key,
            @RequestParam(required = false) ConfigScope scope,
            @RequestParam(required = false) String instrumentModel,
            @Valid @RequestBody ConfigurationUpdateDto dto) {
        ConfigurationResponseDto updatedConfig = configurationService.updateConfiguration(key, scope, instrumentModel, dto);
        return ResponseEntity.ok(updatedConfig);
    }

    @DeleteMapping("/{key}")
    public ResponseEntity<Void> deleteConfiguration(
            @PathVariable String key,
            @RequestParam(required = false) ConfigScope scope,
            @RequestParam(required = false) String instrumentModel) {
        configurationService.deleteConfiguration(key, scope, instrumentModel);
        return ResponseEntity.noContent().build();
    }
}
