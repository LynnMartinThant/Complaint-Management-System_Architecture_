package com.ABC.ABC_FComplaintWebapp.service;

import com.ABC.ABC_FComplaintWebapp.model.Complaint;
import com.ABC.ABC_FComplaintWebapp.repositories.ComplaintRepo;
import com.ABC.ABC_FComplaintWebapp.security.InputSanitizationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Domain service for complaints. Enforces sanitization (F1/D3-DLV), ownership (Wk_003/D3-AAC),
 * and structured audit events (Wk_004/D3-LM).
 */
@Service
public class ComplaintService {

    /**
     * Weakness ID: Wk_004<br>
     * Fix ID: Fix_004<br>
     * D3FEND: D3-LM Logging and Monitoring
     */
    private static final Logger AUDIT = LoggerFactory.getLogger("SECURITY_AUDIT_COMPLAINT");

    private final ComplaintRepo complaintRepository;

    @Autowired
    public ComplaintService(ComplaintRepo complaintRepository) {
        this.complaintRepository = complaintRepository;
    }

    /**
     * Weakness ID: Wk_003<br>
     * Fix ID: Fix_003<br>
     * D3FEND: D3-AAC Attribute-Based Access Control
     */
    public Complaint createComplaint(Complaint complaint, Integer actingUserId) {
        if (actingUserId == null || complaint.getUserId() == null
                || !actingUserId.equals(complaint.getUserId())) {
            throw new IllegalStateException("Acting user must match complaint owner");
        }
        InputSanitizationUtil.requireAllowedCategory(complaint.getCategory());
        // Weakness ID: W1 — Fix F1 / D3-DLV: normalize untrusted text before persistence
        complaint.setUserName(InputSanitizationUtil.sanitizePlainText(complaint.getUserName()));
        complaint.setTitle(InputSanitizationUtil.sanitizePlainText(complaint.getTitle()));
        complaint.setDescription(InputSanitizationUtil.sanitizePlainText(complaint.getDescription()));
        complaint.setCategory(InputSanitizationUtil.sanitizePlainText(complaint.getCategory()));
        complaint.setCreatedAt(LocalDateTime.now());
        complaint.setStatus("Pending");
        Complaint saved = complaintRepository.save(complaint);
        audit("CREATE", actingUserId, saved.getId(), null);
        return saved;
    }

    private void audit(String action, Integer userId, UUID resourceId, String detail) {
        int uid = userId != null ? userId : 0;
        AUDIT.info("action={} userId={} resourceId={} timestamp={} detail={}",
                action, uid, resourceId, Instant.now(), detail);
    }

    public Complaint updateAdminResponse(UUID complaintId, String adminResponse, String status, Integer adminActorId) {
        InputSanitizationUtil.requireAllowedStatus(status);
        String sanitizedResponse = InputSanitizationUtil.sanitizePlainText(adminResponse);
        Optional<Complaint> complaintOpt = complaintRepository.findById(complaintId);
        if (complaintOpt.isEmpty()) {
            return null;
        }
        Complaint complaint = complaintOpt.get();
        complaint.setAdminResponse(sanitizedResponse);
        complaint.setStatus(status.trim());
        complaint.setUpdatedAt(LocalDateTime.now());
        Complaint saved = complaintRepository.save(complaint);
        audit("UPDATE", adminActorId, complaintId, "admin_response");
        return saved;
    }

    public Complaint getComplaintById(UUID id) {
        Complaint c = complaintRepository.findById(id).orElse(null);
        audit("READ", 0, id, c != null ? "hit" : "miss");
        return c;
    }

    public List<Complaint> getAllComplaints() {
        List<Complaint> all = complaintRepository.findAllByOrderByCreatedAtDesc();
        audit("READ_ALL", 0, null, "count=" + all.size());
        return all;
    }

    public List<Complaint> getComplaintsByStatus(String status) {
        InputSanitizationUtil.requireAllowedStatus(status);
        List<Complaint> list = complaintRepository.findByStatus(status.trim());
        audit("READ_BY_STATUS", 0, null, "status=" + status + " count=" + list.size());
        return list;
    }

    public List<Complaint> getComplaintsByUserId(Integer userId, Integer actingUserId) {
        if (actingUserId == null || userId == null || !actingUserId.equals(userId)) {
            throw new IllegalStateException("Acting user must match requested user");
        }
        List<Complaint> list = complaintRepository.findByUserIdOrderByCreatedAtDesc(userId);
        audit("READ_BY_USER", actingUserId, null, "count=" + list.size());
        return list;
    }
}
