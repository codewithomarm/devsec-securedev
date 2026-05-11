package com.devsec.secure_demo_api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    /**
     * 3–30 chars, letters/digits/underscore/hyphen only.
     * Allow-list pattern prevents special characters used in SQL injection and XSS.
     */
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
    @Pattern(
            regexp = "^[a-zA-Z0-9_\\-]+$",
            message = "Username may only contain letters, digits, underscores and hyphens"
    )
    private String username;

    /**
     * Standard e-mail format validated by the framework.
     * Max 254 chars follows RFC 5321.
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid address")
    @Size(max = 254, message = "Email must not exceed 254 characters")
    private String email;

    /**
     * Password must be 8–72 chars and contain at least one uppercase letter,
     * one lowercase letter, one digit and one special character.
     * 72-char upper limit matches bcrypt's effective input length.
     */
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z\\d]).+$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, one digit and one special character"
    )
    private String password;
}

