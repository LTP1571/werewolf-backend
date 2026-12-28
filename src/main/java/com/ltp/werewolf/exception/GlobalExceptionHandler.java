package com.ltp.werewolf.exception;

import com.ltp.werewolf.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(FactionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFactionNotFound(FactionNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    @ExceptionHandler(GameRoleNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleGameRoleNotFound(GameRoleNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    @ExceptionHandler(FactionHasRolesException.class)
    public ResponseEntity<ErrorResponse> handleFactionHasRoles(FactionHasRolesException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleInvalidField(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return build(HttpStatus.BAD_REQUEST, "Validation failed", errors);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String expectedType;
        if (ex.getRequiredType() != null) {
            expectedType = ex.getRequiredType().getSimpleName();
        } else {
            expectedType = "unknown";
        }
        Map<String, String> errors = new HashMap<>();
        errors.put(ex.getName(), "Invalid value '" + ex.getValue() + "', expected type " + expectedType);
        return build(HttpStatus.BAD_REQUEST, "Invalid parameter", errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, "Malformed JSON request", null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        log.warn("Database constraint violation: {}", ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, "The operation violates a database constraint", null);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {
        ResponseEntity<ErrorResponse> response;
        if (ex instanceof org.springframework.web.ErrorResponse error) {
            response = ResponseEntity.status(error.getStatusCode())
                    .headers(error.getHeaders())
                    .body(new ErrorResponse("Request failed", null));
        } else {
            response = build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error", null);
        }

        if (response.getStatusCode().is5xxServerError()) {
            log.error("Request failed with status {}", response.getStatusCode(), ex);
        } else {
            log.warn("Request rejected with status {}: {}", response.getStatusCode(), ex.getMessage());
        }
        return response;
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, Map<String, String> errors) {
        return ResponseEntity.status(status).body(new ErrorResponse(message, errors));
    }
}