package com.stockmarket.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.stockmarket.application.exceptions.InvalidTradeException;
import com.stockmarket.application.exceptions.ResourceNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Jeśli akcja nie istnieje (404) [cite: 15]
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Void> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    // Jeśli brakuje akcji w banku (buy) lub w portfelu (sell) (400) [cite: 16, 17]
    @ExceptionHandler(InvalidTradeException.class)
    public ResponseEntity<Void> handleInvalidTrade(InvalidTradeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
}