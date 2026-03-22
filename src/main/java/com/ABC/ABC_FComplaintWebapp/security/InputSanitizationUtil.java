package com.ABC.ABC_FComplaintWebapp.security;

import java.util.Set;

/**
 * Server-side normalization and allow-list checks for untrusted text (complaint fields).
 * <p>
 * Weakness ID: W1<br>
 * Fix ID: F1 – Server-side input validation<br>
 * STRIDE: Tampering<br>
 * OWASP: A03 Injection<br>
 * CWE: CWE-20<br>
 * CIA: Integrity<br>
 * ASVS: V2 – Input Validation<br>
 * D3FEND: D3-DLV Domain Logic Validation<br>
 * {@code clean_text = sanitize(user_input)}
 */
public final class InputSanitizationUtil {

    private static final Set<String> ALLOWED_CATEGORIES = Set.of(
            "ATM Issue", "Fraud", "Technical Issue", "Transaction Delay",
            "Loan Issue", "Profile Issue", "Card Delivery", "Customer Service",
            "Security Issue", "Statement Issue"
    );

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "Pending", "In Process", "Closed"
    );

    private InputSanitizationUtil() {
    }

    public static String sanitizePlainText(String userInput) {
        if (userInput == null) {
            return null;
        }
        String clean_text = userInput.trim().replace("\0", "");
        return clean_text;
    }

    public static void requireAllowedCategory(String category) {
        if (category == null || !ALLOWED_CATEGORIES.contains(category.trim())) {
            throw new IllegalArgumentException("Invalid complaint category");
        }
    }

    public static void requireAllowedStatus(String status) {
        if (status == null || !ALLOWED_STATUSES.contains(status.trim())) {
            throw new IllegalArgumentException("Invalid complaint status");
        }
    }
}
