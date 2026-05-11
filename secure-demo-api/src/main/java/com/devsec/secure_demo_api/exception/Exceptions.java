package com.devsec.secure_demo_api.exception;

public final class Exceptions {

    private Exceptions() {}

    // ── 409 ───────────────────────────────────────────────────────────────────
    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) { super(message); }
    }

    // ── 401 ───────────────────────────────────────────────────────────────────
    public static class InvalidCredentialsException extends RuntimeException {
        public InvalidCredentialsException() { super("Invalid credentials"); }
    }

    public static class TokenException extends RuntimeException {
        public TokenException(String message) { super(message); }
    }

    // ── 404 ───────────────────────────────────────────────────────────────────
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) { super(message); }
    }

    // ── 422 ───────────────────────────────────────────────────────────────────
    public static class ValidationException extends RuntimeException {
        public ValidationException(String message) { super(message); }
    }
}
