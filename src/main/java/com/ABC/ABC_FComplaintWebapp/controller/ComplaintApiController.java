package com.ABC.ABC_FComplaintWebapp.controller;

import com.ABC.ABC_FComplaintWebapp.model.Complaint;
import com.ABC.ABC_FComplaintWebapp.security.ComplaintSafeResponse;
import com.ABC.ABC_FComplaintWebapp.security.OutputEncodingUtil;
import com.ABC.ABC_FComplaintWebapp.service.ComplaintService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintApiController {

    private final ComplaintService complaintService;

    public ComplaintApiController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintSafeResponse> getById(@PathVariable UUID id) {
        Complaint c = complaintService.getComplaintById(id);
        if (c == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(OutputEncodingUtil.toSafeApiResponse(c));
    }
}
