package com.intern.instrument_service_backend.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    // ! errors for Instrument
    DUPLICATE_INSTRUMENT(1000, HttpStatus.BAD_REQUEST),
    INVALID_INSTRUMENT_MODEL(1001, HttpStatus.BAD_REQUEST),
    INVALID_INSTRUMENT_STATUS_TRANSITION(1002, HttpStatus.BAD_REQUEST),

    // ! errors for reagents
    INSUFFICIENT_REAGENTS(2000, HttpStatus.BAD_REQUEST),


    ENTITY_NOT_FOUND(3000, HttpStatus.NOT_FOUND),
    VALIDATION_ERROR(3001, HttpStatus.BAD_REQUEST);
    private final int code;
    private final HttpStatus statusCode;

    ErrorCode(int code, HttpStatus statusCode) {
        this.code = code;
        this.statusCode = statusCode;
    }

    public int getCode() {
        return code;
    }

    public HttpStatus getStatusCode() {
        return statusCode;
    }
}
