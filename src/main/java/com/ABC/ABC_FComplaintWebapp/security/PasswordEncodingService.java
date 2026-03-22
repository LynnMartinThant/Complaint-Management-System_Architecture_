package com.ABC.ABC_FComplaintWebapp.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Weakness ID: Wk_001<br>
 * Fix ID: Fix_001<br>
 * STRIDE: Information Disclosure (credential storage)<br>
 * OWASP: A02 Cryptographic Failures<br>
 * CWE: CWE-916<br>
 * CIA: Confidentiality<br>
 * ASVS: V2 – Authentication<br>
 * D3FEND: D3-PH Password Hashing
 * <p>
 * Bcrypt with per-hash salt and configurable strength (work factor).
 */
@Component
public class PasswordEncodingService {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public String encodePassword(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    public boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
}
