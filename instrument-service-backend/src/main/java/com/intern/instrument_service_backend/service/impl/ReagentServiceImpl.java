package com.intern.instrument_service_backend.service.impl;

import com.intern.instrument_service_backend.dto.ReagentCreateDto;
import com.intern.instrument_service_backend.dto.ReagentResponseDto;
import com.intern.instrument_service_backend.entity.Instrument;
import com.intern.instrument_service_backend.entity.Reagent;
import com.intern.instrument_service_backend.entity.ReagentHistory;
import com.intern.instrument_service_backend.exception.ResourceNotFoundException;
import com.intern.instrument_service_backend.mapper.ReagentMapper;
import com.intern.instrument_service_backend.repository.InstrumentRepository;
import com.intern.instrument_service_backend.repository.ReagentHistoryRepository;
import com.intern.instrument_service_backend.repository.ReagentRepository;
import com.intern.instrument_service_backend.service.ReagentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReagentServiceImpl implements ReagentService {

    private final ReagentRepository reagentRepository;
    private final InstrumentRepository instrumentRepository;
    private final ReagentHistoryRepository reagentHistoryRepository;
    private final ReagentMapper reagentMapper;

    @Override
    @Transactional
    public ReagentResponseDto createReagent(UUID instrumentId, ReagentCreateDto reagentCreateDto) {
        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> new ResourceNotFoundException("Instrument not found with id: " + instrumentId));

        Reagent reagent = reagentMapper.toEntity(reagentCreateDto);
        reagent.setInstrument(instrument);

        Reagent savedReagent = reagentRepository.save(reagent);

        ReagentHistory history = new ReagentHistory();
        history.setReagent(savedReagent);
        history.setEventType("INSTALLED");
        history.setQuantityChange(savedReagent.getQuantity());
        reagentHistoryRepository.save(history);

        return reagentMapper.toResponseDto(savedReagent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReagentResponseDto> getAllReagentsByInstrumentId(UUID instrumentId) {
        return reagentRepository.findByInstrumentId(instrumentId).stream()
                .map(reagentMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ReagentResponseDto getReagentById(UUID reagentId) {
        Reagent reagent = reagentRepository.findById(reagentId)
                .orElseThrow(() -> new ResourceNotFoundException("Reagent not found with id: " + reagentId));
        return reagentMapper.toResponseDto(reagent);
    }

    @Override
    @Transactional
    public void deleteReagent(UUID reagentId) {
        Reagent reagent = reagentRepository.findById(reagentId)
                .orElseThrow(() -> new ResourceNotFoundException("Reagent not found with id: " + reagentId));

        ReagentHistory history = new ReagentHistory();
        history.setReagent(reagent);
        history.setEventType("REMOVED");
        reagentHistoryRepository.save(history);

        reagentRepository.delete(reagent);
    }
}
