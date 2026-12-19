package com.koraxdd.requestlab.common.exception;

import com.koraxdd.requestlab.common.exception.dto.ApiErrorResponse;
import com.koraxdd.requestlab.common.exception.dto.ValidationErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception e) {
        log.error("Unhandled exception", e);

        ApiErrorResponse response = new ApiErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred"
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleNotValid(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(fieldError -> errors.put(
                fieldError.getField(),
                fieldError.getDefaultMessage()
        ));

        ValidationErrorResponse response = new ValidationErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                errors
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(EmailAlreadyTakenException.class)
    public ResponseEntity<ValidationErrorResponse> handleConflict(EmailAlreadyTakenException e) {
        ValidationErrorResponse response = new ValidationErrorResponse(
                HttpStatus.CONFLICT.value(),
                e.getMessage(),
                Map.of("email", e.getMessage())
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials(BadCredentialsException e) {
        ApiErrorResponse response = new ApiErrorResponse(HttpStatus.UNAUTHORIZED.value(), "Invalid email or password");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(RequestExecutionException.class)
    public ResponseEntity<ApiErrorResponse> handleRequestExecution(RequestExecutionException e) {
        ApiErrorResponse response = new ApiErrorResponse(e.getStatus().value(), e.getMessage());

        return ResponseEntity.status(e.getStatus()).body(response);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDataViolation(DataIntegrityViolationException e) {
        Throwable cause = e.getMostSpecificCause();

        if (cause instanceof SQLException ex) {
            if ("23505".equals(ex.getSQLState()) && ex.getMessage().contains("uq_collections_user_name")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new ApiErrorResponse(
                                HttpStatus.CONFLICT.value(),
                                "Collection with that name already exists"
                        ));
            }
        }

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiErrorResponse(HttpStatus.CONFLICT.value(), "Data integrity violation"));
    }
}
