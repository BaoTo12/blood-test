package com.intern.instrument_service_backend.exception;

import com.intern.instrument_service_backend.dto.ErrorResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponseDto> handleAppException(AppException ex, WebRequest request) {
        String path = ((ServletWebRequest) request).getRequest().getRequestURI();
        ErrorResponseDto errorResponse = ErrorResponseDto.builder()
                .timestamp(LocalDateTime.now())
                .status(ex.getErrorCode().getStatusCode().value())
                .error(ex.getErrorCode().getStatusCode().getReasonPhrase())
                .message(ex.getMessage())
                .path(path)
                .errorCode(ex.getErrorCode().getCode())
                .build();
        return new ResponseEntity<>(errorResponse, ex.getErrorCode().getStatusCode());
    }
}