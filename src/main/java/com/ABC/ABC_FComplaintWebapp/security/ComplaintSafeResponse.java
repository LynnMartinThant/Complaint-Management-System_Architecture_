package com.ABC.ABC_FComplaintWebapp.security;

/**
 * Complaint fields encoded for safe inclusion in JSON or other non-HTML contexts (Fix_002 / D3-OTV).
 */
public record ComplaintSafeResponse(
        String id,
        String userName,
        String title,
        String description,
        String category,
        String status,
        String adminResponse,
        String createdAt,
        String updatedAt
) {
}
