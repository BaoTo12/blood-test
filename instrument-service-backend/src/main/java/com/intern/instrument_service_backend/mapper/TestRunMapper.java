package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.responses.TestRunResponseDto;
import com.intern.instrument_service_backend.entity.TestRun;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TestRunMapper {
    @Mapping(source = "instrument.id", target = "instrumentId")
    TestRunResponseDto toDto(TestRun testRun);
    List<TestRunResponseDto> toDtoList(List<TestRun> testRuns);
}
