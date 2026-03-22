package com.ABC.ABC_FComplaintWebapp.controller;

import com.ABC.ABC_FComplaintWebapp.model.Complaint;
import com.ABC.ABC_FComplaintWebapp.service.ComplaintService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/complaints")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    private final String[] categories = {
            "ATM Issue", "Fraud", "Technical Issue", "Transaction Delay",
            "Loan Issue", "Profile Issue", "Card Delivery", "Customer Service",
            "Security Issue", "Statement Issue"
    };

    private final String[] statuses = {"Pending", "In Process", "Closed"};

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("complaint", new Complaint());
        model.addAttribute("categories", categories);
        return "create-complaint";
    }

    @PostMapping("/create")
    public String createComplaint(@Valid @ModelAttribute Complaint complaint,
                                  BindingResult bindingResult,
                                  Model model,
                                  HttpServletRequest request) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categories);
            return "create-complaint";
        }
        try {
            Integer acting = resolveActingUserId(request, complaint.getUserId());
            complaintService.createComplaint(complaint, acting);
            return "redirect:/complaints/my-complaints/" + complaint.getUserId();
        } catch (IllegalStateException e) {
            model.addAttribute("errorMessage", "Access denied: " + e.getMessage());
            model.addAttribute("categories", categories);
            return "create-complaint";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error creating complaint: " + e.getMessage());
            model.addAttribute("categories", categories);
            return "create-complaint";
        }
    }

    @GetMapping("/my-complaints/{userId}")
    public String myComplaints(@PathVariable Integer userId, Model model, HttpServletRequest request) {
        try {
            Integer acting = resolveActingUserId(request, userId);
            List<Complaint> complaints = complaintService.getComplaintsByUserId(userId, acting);
            model.addAttribute("complaints", complaints);
            model.addAttribute("userId", userId);
            return "my-complaints";
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage());
        }
    }

    @GetMapping("/admin/all")
    public String adminViewAll(@RequestParam(required = false) String status, Model model) {
        List<Complaint> complaints;
        if (status != null && !status.isEmpty()) {
            if (!java.util.Arrays.asList(statuses).contains(status)) {
                complaints = complaintService.getAllComplaints();
            } else {
                complaints = complaintService.getComplaintsByStatus(status);
                model.addAttribute("selectedStatus", status);
            }
        } else {
            complaints = complaintService.getAllComplaints();
        }
        model.addAttribute("complaints", complaints);
        model.addAttribute("statuses", statuses);
        return "admin-complaints";
    }

    @GetMapping("/admin/update/{id}")
    public String showUpdateForm(@PathVariable UUID id, Model model) {
        Complaint complaint = complaintService.getComplaintById(id);
        if (complaint == null) {
            return "redirect:/complaints/admin/all";
        }
        model.addAttribute("complaint", complaint);
        model.addAttribute("statuses", statuses);
        return "admin-update-response";
    }

    @PostMapping("/admin/update/{id}")
    public String updateAdminResponse(@PathVariable UUID id,
                                      @RequestParam String adminResponse,
                                      @RequestParam String status,
                                      Model model,
                                      HttpServletRequest request) {
        try {
            if (adminResponse == null || adminResponse.trim().isEmpty()) {
                model.addAttribute("errorMessage", "Admin response cannot be empty");
                Complaint complaint = complaintService.getComplaintById(id);
                model.addAttribute("complaint", complaint);
                model.addAttribute("statuses", statuses);
                return "admin-update-response";
            }
            if (!java.util.Arrays.asList(statuses).contains(status)) {
                model.addAttribute("errorMessage", "Invalid status selected");
                Complaint complaint = complaintService.getComplaintById(id);
                model.addAttribute("complaint", complaint);
                model.addAttribute("statuses", statuses);
                return "admin-update-response";
            }
            Integer adminActor = resolveActingUserIdOptional(request);
            complaintService.updateAdminResponse(id, adminResponse, status, adminActor);
            return "redirect:/complaints/admin/all?message=updated";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error updating response: " + e.getMessage());
            Complaint complaint = complaintService.getComplaintById(id);
            model.addAttribute("complaint", complaint);
            model.addAttribute("statuses", statuses);
            return "admin-update-response";
        }
    }

    /**
     * Prefer {@code X-User-Id} from an API gateway or auth layer; otherwise fall back to the
     * route/body user id (demo deployments only).
     */
    private Integer resolveActingUserId(HttpServletRequest request, Integer fallbackUserId) {
        String h = request.getHeader("X-User-Id");
        if (h != null && !h.isBlank()) {
            try {
                return Integer.parseInt(h.trim());
            } catch (NumberFormatException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid X-User-Id");
            }
        }
        return fallbackUserId;
    }

    private Integer resolveActingUserIdOptional(HttpServletRequest request) {
        String h = request.getHeader("X-User-Id");
        if (h == null || h.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(h.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
