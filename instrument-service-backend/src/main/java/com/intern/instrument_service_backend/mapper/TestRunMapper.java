package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.requests.TestRunCreateDto;
import com.intern.instrument_service_backend.dto.responses.TestRunResponseDto;
import com.intern.instrument_service_backend.entity.TestRun;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {TestRunOrderMapper.class})
public interface TestRunMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "runId", ignore = true)
    @Mapping(target = "instrument", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "startedAt", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    TestRun toEntity(TestRunCreateDto dto);

    @Mapping(source = "instrument.id", target = "instrumentId")
    TestRunResponseDto toDto(TestRun entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "runId", ignore = true)
    @Mapping(target = "instrument", ignore = true)
    @Mapping(target = "operatorId", ignore = true)
    @Mapping(target = "startedAt", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "notes", ignore = true)
    void updateEntityFromDto(TestRunCreateDto dto, @MappingTarget TestRun entity);
}