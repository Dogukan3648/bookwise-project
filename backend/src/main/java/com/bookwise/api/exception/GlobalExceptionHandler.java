package com.bookwise.api.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BookwiseException.class)
    public ResponseEntity<ErrorResponse> handleBookwiseException(BookwiseException exception){
        ErrorResponse errorResponse = new ErrorResponse(
                exception.getHttpStatus().value(),
                exception.getMessage(),
                OffsetDateTime.now(ZoneOffset.UTC)
        );
        return new ResponseEntity<>(errorResponse,exception.getHttpStatus());
    }
}
