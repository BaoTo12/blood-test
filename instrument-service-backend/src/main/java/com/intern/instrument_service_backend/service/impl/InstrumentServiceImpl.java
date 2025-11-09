package com.intern.instrument_service_backend.service.impl;

import com.intern.instrument_service_backend.dto.requests.InstrumentCreateDto;
import com.intern.instrument_service_backend.dto.responses.InstrumentResponseDto;
import com.intern.instrument_service_backend.dto.requests.InstrumentUpdateDto;
import com.intern.instrument_service_backend.entity.Instrument;
import com.intern.instrument_service_backend.exception.AppException;
import com.intern.instrument_service_backend.exception.ErrorCode;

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
        log.info("Attempting to create instrument with serial number: {} and model: {}", dto.getSerialNumber(), dto.getModel());
        Optional<Instrument> existingInstrument = instrumentRepository.findBySerialNumberAndModel(dto.getSerialNumber(), dto.getModel());
        if (existingInstrument.isPresent()) {
            log.warn("Duplicate instrument creation attempt for serial number: {} and model: {}", dto.getSerialNumber(), dto.getModel());
            throw new AppException(ErrorCode.DUPLICATE_INSTRUMENT, "Instrument with serial number '" + dto.getSerialNumber() + "' and model '" + dto.getModel() + "' already exists.");
        }

        Instrument instrument = instrumentMapper.toEntity(dto);
        log.info("Saving new instrument: {}", instrument);
        instrument = instrumentRepository.save(instrument);
        log.info("Instrument created successfully with ID: {}", instrument.getId());
        return instrumentMapper.toDto(instrument);
    }

    @Override
    @Transactional(readOnly = true)
    public InstrumentResponseDto getInstrumentById(UUID id) {
        log.info("Fetching instrument with ID: {}", id);
        Instrument instrument = instrumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Instrument not found with ID: {}", id);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + id);
                });
        log.info("Successfully fetched instrument with ID: {}", id);
        return instrumentMapper.toDto(instrument);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstrumentResponseDto> getAllInstruments() {
        log.info("Fetching all instruments.");
        List<InstrumentResponseDto> instruments = instrumentRepository.findAll().stream().map(instrumentMapper::toDto).toList();
        log.info("Found {} instruments.", instruments.size());
        return instruments;
    }

    @Override
    @Transactional
    public InstrumentResponseDto updateInstrument(UUID id, InstrumentUpdateDto dto) {
        log.info("Attempting to update instrument with ID: {}", id);
        Instrument instrument = instrumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Instrument not found with ID: {} for update.", id);
                    return new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + id);
                });

        instrumentMapper.updateEntityFromDto(dto, instrument);
        log.info("Saving updated instrument with ID: {}", instrument.getId());
        instrument = instrumentRepository.save(instrument);
        log.info("Instrument with ID: {} updated successfully.", instrument.getId());
        return instrumentMapper.toDto(instrument);
    }

    @Override
    @Transactional
    public void deleteInstrument(UUID id) {
        log.info("Attempting to delete instrument with ID: {}", id);
        if (!instrumentRepository.existsById(id)) {
            log.warn("Instrument not found with ID: {} for deletion.", id);
            throw new AppException(ErrorCode.ENTITY_NOT_FOUND, "Instrument not found with id: " + id);
        }
        instrumentRepository.deleteById(id);
        log.info("Instrument with ID: {} deleted successfully.", id);
    }
}
