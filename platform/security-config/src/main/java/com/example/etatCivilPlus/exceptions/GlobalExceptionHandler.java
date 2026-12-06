package com.example.etatCivilPlus.exceptions;

import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AppException.class)
    public ResponseEntity<Map<String, Object>> handleAppException(AppException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", ex.getStatus().value());
        body.put("error", ex.getStatus().getReasonPhrase());
        body.put("code", ex.getErrorCode() == null ? "APPLICATION_ERROR" : ex.getErrorCode().code());
        body.put("message", ex.getMessage());
        return ResponseEntity.status(ex.getStatus()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", CommonErrorCode.INVALID_REQUEST.status().value());
        body.put("error", CommonErrorCode.INVALID_REQUEST.status().getReasonPhrase());
        body.put("code", CommonErrorCode.INVALID_REQUEST.code());
        body.put("message", "Validation failed for argument");
        return ResponseEntity.status(CommonErrorCode.INVALID_REQUEST.status()).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(Exception ex) {
        log.error("Unhandled application error", ex);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", CommonErrorCode.INTERNAL_ERROR.status().value());
        body.put("error", CommonErrorCode.INTERNAL_ERROR.status().getReasonPhrase());
        body.put("code", CommonErrorCode.INTERNAL_ERROR.code());
        body.put("message", CommonErrorCode.INTERNAL_ERROR.messageTemplate());
        return ResponseEntity.status(CommonErrorCode.INTERNAL_ERROR.status()).body(body);
    }
}
