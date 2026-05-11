package com.devsec.secure_demo_api.controller;

import com.devsec.secure_demo_api.dto.request.LoginRequest;
import com.devsec.secure_demo_api.dto.request.RegisterRequest;
import com.devsec.secure_demo_api.dto.response.AuthResponse;
import com.devsec.secure_demo_api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * POST /api/auth/register
     *
     * <p>{@code @Valid} triggers Jakarta Bean Validation on the request body.
     * If any constraint is violated, Spring throws {@code MethodArgumentNotValidException}
     * which is handled by {@link com.devsec.secure_demo_api.exception.GlobalExceptionHandler}
     * and returned as a structured 422 JSON response – never a stack trace.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/auth/login
     *
     * Returns 200 + JWT on success, 401 on invalid credentials.
     * The 401 message is always "Invalid credentials" regardless of whether
     * the username or password was wrong (Practice 3 – no enumeration).
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}

