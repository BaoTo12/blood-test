package com.intern.instrument_service_backend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // ! errors for Instrument
    DUPLICATE_INSTRUMENT(1000, HttpStatus.BAD_REQUEST),
    INVALID_INSTRUMENT_MODEL(1001, HttpStatus.BAD_REQUEST),
    INVALID_INSTRUMENT_STATUS_TRANSITION(1002, HttpStatus.BAD_REQUEST),

    // ! errors for reagents
    INSUFFICIENT_REAGENTS(2000, HttpStatus.BAD_REQUEST),
    DUPLICATE_REAGENT_BATCH(2001, HttpStatus.BAD_REQUEST),
    INVALID_REAGENT_EXPIRY_DATE(2002, HttpStatus.BAD_REQUEST),
    INSUFFICIENT_REAGENT_QUANTITY(2003, HttpStatus.BAD_REQUEST),


    ENTITY_NOT_FOUND(3000, HttpStatus.NOT_FOUND),
    VALIDATION_ERROR(3001, HttpStatus.BAD_REQUEST);
    private final int code;
    private final HttpStatus statusCode;

    ErrorCode(int code, HttpStatus statusCode) {
        this.code = code;
        this.statusCode = statusCode;
    }

}
