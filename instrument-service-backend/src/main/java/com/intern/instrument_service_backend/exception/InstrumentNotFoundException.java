package com.intern.instrument_service_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class InstrumentNotFoundException extends ResourceNotFoundException {
    public InstrumentNotFoundException(UUID instrumentId) {
        super("Instrument not found with ID: " + instrumentId);
    }

    public InstrumentNotFoundException(String message) {
        super(message);
    }
}
