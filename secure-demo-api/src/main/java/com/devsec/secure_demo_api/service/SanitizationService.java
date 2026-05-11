package com.devsec.secure_demo_api.service;

import org.owasp.html.HtmlPolicyBuilder;
import org.owasp.html.PolicyFactory;
import org.springframework.stereotype.Service;

@Service
public class SanitizationService {

    /**
     * Policy that strips ALL HTML tags and attributes.
     * Result is plain text – safe to store and return.
     */
    private static final PolicyFactory STRIP_ALL_HTML =
            new HtmlPolicyBuilder().toFactory();  // no allowElements() → allow nothing

    /**
     * Sanitizes a plain-text field (username, display names, etc.).
     *
     * <ul>
     *   <li>Strips all HTML tags.</li>
     *   <li>Trims leading/trailing whitespace.</li>
     *   <li>Normalises internal whitespace to a single space.</li>
     * </ul>
     *
     * @param input raw user-supplied string (may be {@code null})
     * @return sanitized string, or {@code null} if input was {@code null}
     */
    public String sanitizeText(String input) {
        if (input == null) return null;
        String stripped = STRIP_ALL_HTML.sanitize(input);
        return stripped.trim().replaceAll("\\s+", " ");
    }

    /**
     * Sanitizes an e-mail field.
     * Strips HTML and normalises to lower-case (RFC 5321 local-part is
     * case-sensitive but most providers treat it as insensitive – lower-case
     * normalisation prevents duplicate registrations with different casing).
     *
     * @param email raw email value
     * @return sanitized, lower-cased email or {@code null}
     */
    public String sanitizeEmail(String email) {
        if (email == null) return null;
        String stripped = STRIP_ALL_HTML.sanitize(email);
        return stripped.trim().toLowerCase();
    }

    /**
     * Passwords are <strong>not</strong> sanitized – only hashed.
     * Sanitizing passwords could remove legitimate special characters that the
     * user chose for entropy.  The service layer passes passwords directly to
     * BCrypt which handles any encoding issues.
     *
     * <p>This method exists as documentation to make the intentional omission
     * explicit and auditable.
     */
    public String sanitizePassword(String password) {
        // Intentionally a no-op.  BCrypt handles the raw bytes.
        return password;
    }
}
