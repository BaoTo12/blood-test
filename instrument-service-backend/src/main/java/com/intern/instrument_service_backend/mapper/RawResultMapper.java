package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.requests.RawResultCreateDto;
import com.intern.instrument_service_backend.dto.responses.RawResultResponseDto;
import com.intern.instrument_service_backend.entity.RawResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RawResultMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "runId", ignore = true)
    @Mapping(target = "testOrderId", ignore = true)
    @Mapping(target = "sentToMonitoring", ignore = true)
    @Mapping(target = "sentToTestOrder", ignore = true)
    @Mapping(target = "monitoringAckAt", ignore = true)
    @Mapping(target = "testOrderAckAt", ignore = true)
    @Mapping(target = "canDelete", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "sentAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    RawResult toEntity(RawResultCreateDto dto);
    RawResultResponseDto toDto(RawResult entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "runId", ignore = true)
    @Mapping(target = "instrumentId", ignore = true)
    @Mapping(target = "testOrderId", ignore = true)
    @Mapping(target = "barcode", ignore = true)
    @Mapping(target = "hl7Message", ignore = true)
    @Mapping(target = "sentToMonitoring", ignore = true)
    @Mapping(target = "sentToTestOrder", ignore = true)
    @Mapping(target = "monitoringAckAt", ignore = true)
    @Mapping(target = "testOrderAckAt", ignore = true)
    @Mapping(target = "canDelete", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "sentAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    void updateEntityFromDto(RawResultCreateDto dto, @MappingTarget RawResult entity);
}