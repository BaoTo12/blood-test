package com.intern.instrument_service_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

public enum ErrorCode {

    // ! errors for Instrument
    DUPLICATE_INSTRUMENT(1000, HttpStatus.BAD_REQUEST),

    // ! errors for reagents
    INSUFFICIENT_REAGENTS(2000, HttpStatus.BAD_REQUEST),


    ENTITY_NOT_FOUND(3000, HttpStatus.NOT_FOUND);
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
