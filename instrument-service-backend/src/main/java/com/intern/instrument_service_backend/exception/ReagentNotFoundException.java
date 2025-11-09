package com.intern.instrument_service_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ReagentNotFoundException extends ResourceNotFoundException {
    public ReagentNotFoundException(UUID reagentId) {
        super("Reagent not found with ID: " + reagentId);
    }

    public ReagentNotFoundException(String message) {
        super(message);
    }
}
