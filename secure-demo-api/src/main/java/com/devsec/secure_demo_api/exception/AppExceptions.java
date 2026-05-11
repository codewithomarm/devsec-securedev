package com.devsec.secure_demo_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a registration payload violates a uniqueness constraint
 * (username or email already taken).
 */
@ResponseStatus(HttpStatus.CONFLICT)
class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}

/**
 * Thrown when login credentials do not match any stored user.
 * The message is intentionally generic to prevent user-enumeration.
 */
@ResponseStatus(HttpStatus.UNAUTHORIZED)
class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Invalid credentials");  // never reveals whether username or password was wrong
    }
}

/**
 * Thrown when a JWT is missing, expired or tampered with.
 */
@ResponseStatus(HttpStatus.UNAUTHORIZED)
class TokenException extends RuntimeException {
    public TokenException(String message) { super(message); }
}

/**
 * Generic 404 – resource not found.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) { super(message); }
}
