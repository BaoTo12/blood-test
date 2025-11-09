package com.intern.instrument_service_backend.service.impl;

import com.intern.instrument_service_backend.dto.InstrumentCreateDto;
import com.intern.instrument_service_backend.dto.InstrumentResponseDto;
import com.intern.instrument_service_backend.dto.InstrumentUpdateDto;
import com.intern.instrument_service_backend.entity.Instrument;
import com.intern.instrument_service_backend.exception.DuplicateInstrumentException;
import com.intern.instrument_service_backend.exception.ResourceNotFoundException;
import com.intern.instrument_service_backend.mapper.InstrumentMapper;
import com.intern.instrument_service_backend.repository.InstrumentRepository;
import com.intern.instrument_service_backend.service.InstrumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InstrumentServiceImpl implements InstrumentService {

    private final InstrumentRepository instrumentRepository;
    private final InstrumentMapper instrumentMapper;

    @Override
    @Transactional
    public InstrumentResponseDto createInstrument(InstrumentCreateDto dto) {
        Optional<Instrument> existingInstrument = instrumentRepository.findBySerialNumberAndModel(dto.getSerialNumber(), dto.getModel());
        if (existingInstrument.isPresent()) {
            throw new DuplicateInstrumentException("Instrument with serial number '" + dto.getSerialNumber() + "' and model '" + dto.getModel() + "' already exists.");
        }

        Instrument instrument = instrumentMapper.toEntity(dto);
        log.info(String.valueOf(instrument));
        instrument = instrumentRepository.save(instrument);
        return instrumentMapper.toDto(instrument);
    }

    @Override
    @Transactional(readOnly = true)
    public InstrumentResponseDto getInstrumentById(UUID id) {
        Instrument instrument = instrumentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instrument not found with id: " + id));
        return instrumentMapper.toDto(instrument);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstrumentResponseDto> getAllInstruments() {
        return instrumentRepository.findAll().stream().map(instrumentMapper::toDto).toList();
    }

    @Override
    @Transactional
    public InstrumentResponseDto updateInstrument(UUID id, InstrumentUpdateDto dto) {
        Instrument instrument = instrumentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instrument not found with id: " + id));

        instrumentMapper.updateEntityFromDto(dto, instrument);
        instrument = instrumentRepository.save(instrument);
        return instrumentMapper.toDto(instrument);
    }

    @Override
    @Transactional
    public void deleteInstrument(UUID id) {
        if (!instrumentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Instrument not found with id: " + id);
        }
        instrumentRepository.deleteById(id);
    }
}
