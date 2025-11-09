package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.requests.ReagentBatchCreateDto;
import com.intern.instrument_service_backend.dto.responses.ReagentBatchResponseDto;
import com.intern.instrument_service_backend.entity.ReagentBatch;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ReagentBatchMapper {
    ReagentBatch toEntity(ReagentBatchCreateDto dto);
    ReagentBatchResponseDto toDto(ReagentBatch entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vendorSupplyId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(ReagentBatchCreateDto dto, @MappingTarget ReagentBatch entity);
}
