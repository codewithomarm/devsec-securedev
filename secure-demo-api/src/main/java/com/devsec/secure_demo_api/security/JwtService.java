package com.devsec.secure_demo_api.security;

import com.devsec.secure_demo_api.exception.Exceptions;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
@Slf4j
public class JwtService {

    private final SecretKey key;
    private final long expirationMs;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms}") long expirationMs) {

        // The secret in application.yml must be at least 32 ASCII chars (256 bits).
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationMs = expirationMs;
    }

    // ── Token generation ──────────────────────────────────────────────────────

    /**
     * Generates a signed JWT whose subject is the username.
     * Only the username is embedded – no roles, no email, no internal IDs.
     */
    public String generateToken(String username) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(key)
                .compact();
    }

    // ── Token validation & extraction ─────────────────────────────────────────

    /**
     * Validates the token and returns the username (subject).
     *
     * @throws Exceptions.TokenException with a safe message on any failure
     */
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exceptions.TokenException e) {
            return false;
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Claims parseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

        } catch (ExpiredJwtException e) {
            log.warn("JWT expired");
            throw new Exceptions.TokenException("Token has expired");

        } catch (MalformedJwtException | IllegalArgumentException e) {
            log.warn("Malformed JWT");
            throw new Exceptions.TokenException("Invalid token");

        } catch (SecurityException e) {
            log.warn("JWT signature validation failed");
            throw new Exceptions.TokenException("Invalid token signature");

        } catch (JwtException e) {
            log.warn("JWT error: {}", e.getClass().getSimpleName());
            throw new Exceptions.TokenException("Token error");
        }
    }
}

