package com.ABC.ABC_FComplaintWebapp.security;

import com.ABC.ABC_FComplaintWebapp.model.Complaint;
import org.springframework.web.util.HtmlUtils;

import java.time.format.DateTimeFormatter;

/**
 * Weakness ID: Wk_002<br>
 * Fix ID: Fix_002<br>
 * STRIDE: Information Disclosure (unsafe rendering channels)<br>
 * OWASP: A03 Injection (XSS)<br>
 * CWE: CWE-116<br>
 * CIA: Integrity<br>
 * ASVS: V5 – Validation, Sanitization and Encoding<br>
 * D3FEND: D3-OTV Output Transfer Validation
 * <p>
 * HTML entity encoding for non-HTML response channels (e.g. JSON APIs). Thymeleaf {@code th:text}
 * already performs contextual escaping for HTML views.
 */
public final class OutputEncodingUtil {

    private static final DateTimeFormatter ISO_FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private OutputEncodingUtil() {
    }

    public static String htmlEscape(String value) {
        if (value == null) {
            return null;
        }
        return HtmlUtils.htmlEscape(value);
    }

    public static ComplaintSafeResponse toSafeApiResponse(Complaint c) {
        if (c == null) {
            return null;
        }
        String created = c.getCreatedAt() != null ? ISO_FMT.format(c.getCreatedAt()) : null;
        String updated = c.getUpdatedAt() != null ? ISO_FMT.format(c.getUpdatedAt()) : null;
        return new ComplaintSafeResponse(
                c.getId() != null ? c.getId().toString() : null,
                htmlEscape(c.getUserName()),
                htmlEscape(c.getTitle()),
                htmlEscape(c.getDescription()),
                htmlEscape(c.getCategory()),
                htmlEscape(c.getStatus()),
                htmlEscape(c.getAdminResponse()),
                created,
                updated
        );
    }
}
