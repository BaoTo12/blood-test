package com.intern.instrument_service_backend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // ! errors for Instrument
    DUPLICATE_INSTRUMENT(1000, HttpStatus.BAD_REQUEST),
    INVALID_INSTRUMENT_MODEL(1001, HttpStatus.BAD_REQUEST),
    INVALID_INSTRUMENT_STATUS_TRANSITION(1002, HttpStatus.BAD_REQUEST),
    ACTIVE_TEST_RUN_EXISTS(1003, HttpStatus.BAD_REQUEST),
    INVALID_INSTRUMENT_STATUS(1004, HttpStatus.BAD_REQUEST),

    // ! errors for reagents
    INSUFFICIENT_REAGENTS(2000, HttpStatus.BAD_REQUEST),
    DUPLICATE_REAGENT_BATCH(2001, HttpStatus.BAD_REQUEST),
    INVALID_REAGENT_EXPIRY_DATE(2002, HttpStatus.BAD_REQUEST),
    INSUFFICIENT_REAGENT_QUANTITY(2003, HttpStatus.BAD_REQUEST),


    // ! errors for configuration
    CONFIGURATION_NOT_FOUND(3000, HttpStatus.BAD_REQUEST),
    INVALID_CONFIGURATION(3001, HttpStatus.BAD_REQUEST),

    ENTITY_NOT_FOUND(8000, HttpStatus.NOT_FOUND),
    VALIDATION_ERROR(8001, HttpStatus.BAD_REQUEST),
    NOT_SUPPORT_UNIT(8002, HttpStatus.BAD_REQUEST);
    private final int code;
    private final HttpStatus statusCode;

    ErrorCode(int code, HttpStatus statusCode) {
        this.code = code;
        this.statusCode = statusCode;
    }

}
