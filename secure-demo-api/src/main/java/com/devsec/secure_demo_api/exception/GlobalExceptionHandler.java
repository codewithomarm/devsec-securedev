package com.devsec.secure_demo_api.exception;

import com.devsec.secure_demo_api.dto.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.nio.file.AccessDeniedException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // ── Validation failure (Bean Validation via @Valid) ────────────────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fe ->
                fieldErrors.put(fe.getField(), fe.getDefaultMessage())
        );

        return response(HttpStatus.UNPROCESSABLE_ENTITY,
                "Validation failed", fieldErrors);
    }

    // ── Malformed / unreadable JSON body ─────────────────────────────────────
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        log.warn("Malformed request body: {}", ex.getMessage());
        return response(HttpStatus.BAD_REQUEST, "Malformed request body", null);
    }

    // ── Domain: conflict (username/email taken) ───────────────────────────────
    @ExceptionHandler(Exceptions.ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(Exceptions.ConflictException ex) {
        return response(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    // ── Domain: bad credentials ───────────────────────────────────────────────
    @ExceptionHandler(Exceptions.InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(
            Exceptions.InvalidCredentialsException ex) {
        return response(HttpStatus.UNAUTHORIZED, ex.getMessage(), null);
    }

    // ── Domain: JWT issues ────────────────────────────────────────────────────
    @ExceptionHandler(Exceptions.TokenException.class)
    public ResponseEntity<ErrorResponse> handleToken(Exceptions.TokenException ex) {
        return response(HttpStatus.UNAUTHORIZED, ex.getMessage(), null);
    }

    // ── Domain: resource not found ────────────────────────────────────────────
    @ExceptionHandler(Exceptions.ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(Exceptions.ResourceNotFoundException ex) {
        return response(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    // ── Spring Security: access denied ────────────────────────────────────────
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        return response(HttpStatus.FORBIDDEN, "Access denied", null);
    }

    // ── Wrong HTTP method ─────────────────────────────────────────────────────
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException ex) {
        return response(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed", null);
    }

    // ── No route found ────────────────────────────────────────────────────────
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandler(NoHandlerFoundException ex) {
        return response(HttpStatus.NOT_FOUND, "Route not found", null);
    }

    // ── Catch-all: unexpected exceptions ─────────────────────────────────────
    /**
     * Logs the full exception server-side (for debugging) but sends only a
     * generic message to the client – no stack trace, no class names.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Unexpected error: ", ex);   // full trace in server logs only
        return response(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred", null);
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    private ResponseEntity<ErrorResponse> response(HttpStatus status,
                                                   String message,
                                                   Map<String, String> fieldErrors) {
        ErrorResponse body = ErrorResponse.builder()
                .status(status.value())
                .message(message)
                .timestamp(Instant.now())
                .fieldErrors(fieldErrors)
                .build();
        return ResponseEntity.status(status).body(body);
    }
}
