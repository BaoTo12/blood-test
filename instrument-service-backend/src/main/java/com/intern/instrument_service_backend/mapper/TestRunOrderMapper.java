package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.requests.TestRunOrderCreateDto;
import com.intern.instrument_service_backend.dto.responses.TestRunOrderResponseDto;
import com.intern.instrument_service_backend.entity.TestRunOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TestRunOrderMapper {

    @Mapping(source = "id.testOrderId", target = "testOrderId")
    TestRunOrderResponseDto toDto(TestRunOrder entity);

    @Mapping(target = "id", ignore = true)
    TestRunOrder toEntity(TestRunOrderCreateDto dto);
}
