package com.springai.guardrail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Global exception handler for guardrail violations. */
@RestControllerAdvice
public class GuardrailExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GuardrailExceptionHandler.class);

    @ExceptionHandler(ToolGuardrailException.class)
    public ResponseEntity<Map<String, Object>> handleGuardrailException(ToolGuardrailException ex) {
        logger.warn("Guardrail exception: {}", ex.getDetailedMessage());
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.FORBIDDEN.value());
        response.put("error", "Security Constraint Violated");
        response.put("message", ex.getMessage());
        response.put("guardrailType", ex.getGuardrailType());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(Exception ex) {
        logger.error("Unexpected error", ex);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.put("error", "Internal Server Error");
        response.put("message", "An unexpected error occurred. Please try again later.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
