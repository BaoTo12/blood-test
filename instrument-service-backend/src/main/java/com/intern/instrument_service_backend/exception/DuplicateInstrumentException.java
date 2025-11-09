package com.intern.instrument_service_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateInstrumentException extends RuntimeException {
    public DuplicateInstrumentException(String message) {
        super(message);
    }
}
