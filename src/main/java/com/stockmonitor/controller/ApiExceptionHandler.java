package com.stockmonitor.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.stockmonitor.exception.MarketDataException;
import com.stockmonitor.exception.SymbolNotFoundException;

/**
 * Turns errors into JSON responses of the form {"message": "..."}, which is what the
 * front-end shows to the user.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /** Errors raised by the controllers themselves (invalid ticker, duplicate, list full, ...). */
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, String>> status(ResponseStatusException e) {
        String message = e.getReason() == null ? "Request failed" : e.getReason();
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", message));
    }

    @ExceptionHandler(SymbolNotFoundException.class)
    ResponseEntity<Map<String, String>> unknownSymbol(SymbolNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(MarketDataException.class)
    ResponseEntity<Map<String, String>> marketDataProblem(MarketDataException e) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("message", e.getMessage()));
    }
}
