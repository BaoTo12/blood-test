package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.responses.VendorSupplyResponseDto;
import com.intern.instrument_service_backend.entity.VendorSupply;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface VendorSupplyMapper {
    VendorSupplyResponseDto toVendorSupplyResponseDto(VendorSupply vendorSupply);
    List<VendorSupplyResponseDto> toDtoList(List<VendorSupply> vendorSupplies);
}