package com.intern.instrument_service_backend.mapper;

import com.intern.instrument_service_backend.dto.requests.ReagentCreateDto;
import com.intern.instrument_service_backend.dto.responses.ReagentHistoryResponseDto;
import com.intern.instrument_service_backend.dto.responses.ReagentResponseDto;
import com.intern.instrument_service_backend.entity.Reagent;
import com.intern.instrument_service_backend.entity.ReagentHistory;
import com.intern.instrument_service_backend.entity.VendorSupply;
import com.intern.instrument_service_backend.repository.VendorSupplyRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class ReagentMapper { // Changed to abstract class

    @Autowired
    protected VendorSupplyRepository vendorSupplyRepository; // Injected repository

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "instrument", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "currentQuantity", source = "initialQuantity")
    @Mapping(source = "dto.vendorSupplyId", target = "vendorId") // Map UUID to VendorSupply entity
    public abstract Reagent toEntity(ReagentCreateDto dto); // Changed to abstract method

    @Mapping(source = "instrument.id", target = "instrumentId")
    @Mapping(source = "vendorId.id", target = "vendorSupplyId")
    public abstract ReagentResponseDto toDto(Reagent reagent); // Changed to abstract method

    public abstract List<ReagentResponseDto> toDtoList(List<Reagent> reagents); // Changed to abstract method

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "instrument", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(source = "dto.vendorSupplyId", target = "vendorId") // Map UUID to VendorSupply entity
    public abstract void updateEntityFromDto(ReagentCreateDto dto, @MappingTarget Reagent entity); // Changed to abstract method

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reagentId", source = "reagent.id")
    @Mapping(target = "createdAt", ignore = true)
    public abstract ReagentHistoryResponseDto toHistoryDto(ReagentHistory reagentHistory); // Changed to abstract method

    public abstract List<ReagentHistoryResponseDto> toHistoryDtoList(List<ReagentHistory> reagentHistories); // Changed to abstract method

    // Custom mapping method to resolve VendorSupply from UUID
    protected VendorSupply map(UUID id) {
        if (id == null) {
            return null;
        }
        return vendorSupplyRepository.findById(id).orElse(null); // Use findById
    }
}