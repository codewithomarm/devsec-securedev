package com.devsec.secure_demo_api.service;

import com.devsec.secure_demo_api.dto.request.LoginRequest;
import com.devsec.secure_demo_api.dto.request.RegisterRequest;
import com.devsec.secure_demo_api.dto.response.AuthResponse;
import com.devsec.secure_demo_api.exception.Exceptions;
import com.devsec.secure_demo_api.model.AppUser;
import com.devsec.secure_demo_api.repository.AppUserRepository;
import com.devsec.secure_demo_api.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SanitizationService sanitizer;

    // ── Register ──────────────────────────────────────────────────────────────

    /**
     * Creates a new user account.
     *
     * @param request validated register DTO
     * @return JWT + username on success
     * @throws Exceptions.ConflictException if username or email is already taken
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        // ── Practice 2: Sanitize all inputs before any use ────────────────────
        String username = sanitizer.sanitizeText(request.getUsername());
        String email    = sanitizer.sanitizeEmail(request.getEmail());
        // Password is NOT sanitized – only hashed (see SanitizationService javadoc)
        String rawPassword = request.getPassword();

        // ── Practice 1: Business-level uniqueness validation ──────────────────
        if (userRepository.existsByUsername(username)) {
            throw new Exceptions.ConflictException("Username is already taken");
        }
        if (userRepository.existsByEmail(email)) {
            throw new Exceptions.ConflictException("Email is already registered");
        }

        // ── Build and persist the user ────────────────────────────────────────
        AppUser user = AppUser.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword)) // BCrypt hash
                .build();

        userRepository.save(user);
        log.info("New user registered: {}", username); // username is safe to log; password is not

        String token = jwtService.generateToken(username);
        return new AuthResponse(token, username);
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    /**
     * Authenticates an existing user.
     *
     * @param request validated login DTO
     * @return JWT + username on success
     * @throws Exceptions.InvalidCredentialsException on any authentication failure
     *         (generic message – does not reveal whether username or password
     *          was wrong, preventing user-enumeration attacks)
     */
    public AuthResponse login(LoginRequest request) {

        // Sanitize username; password is not sanitized (see register javadoc)
        String username = sanitizer.sanitizeText(request.getUsername());

        // ── Practice 3: Wrap DB access; return only safe error ────────────────
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(Exceptions.InvalidCredentialsException::new);

        // BCrypt.matches() is timing-safe (constant-time comparison)
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Failed login attempt for user: {}", username);
            throw new Exceptions.InvalidCredentialsException();
        }

        log.info("User logged in: {}", username);
        String token = jwtService.generateToken(username);
        return new AuthResponse(token, username);
    }
}
