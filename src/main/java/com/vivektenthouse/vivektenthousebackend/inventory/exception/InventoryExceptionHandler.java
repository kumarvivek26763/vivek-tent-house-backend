package com.vivektenthouse.vivektenthousebackend.inventory.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(basePackages = "com.vivektenthouse.vivektenthousebackend.inventory")
public class InventoryExceptionHandler {

    @ExceptionHandler(InventoryConflictException.class)
    public ResponseEntity<Map<String, Object>> handleInventoryConflict(InventoryConflictException exception,
                                                                       HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, exception.getMessage(), request);
    }

    @ExceptionHandler(InvalidInventoryRequestException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidRequest(InvalidInventoryRequestException exception,
                                                                    HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<Map<String, Object>> handleConcurrencyConflict(ConcurrencyFailureException exception,
                                                                         HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT,
                "Concurrent inventory update conflict; please retry the operation", request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(
            DataIntegrityViolationException exception,
            HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT,
                "Inventory operation violates a data integrity constraint", request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableMessage(HttpMessageNotReadableException exception,
                                                                       HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Malformed or invalid request body", request);
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message,
                                                              HttpServletRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        body.put("path", request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}
