
package com.krushisaheli.complaint.controller;

import com.krushisaheli.complaint.dto.AdminComplaintUpdateRequest;
import com.krushisaheli.complaint.dto.ComplaintResponse;
import com.krushisaheli.complaint.dto.CreateComplaintRequest;
import com.krushisaheli.complaint.enums.ComplaintStatus;
import com.krushisaheli.complaint.service.ComplaintService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    // Submit a complaint
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComplaintResponse createComplaint(
            @Valid @RequestBody CreateComplaintRequest request,
            Authentication authentication
    ) {
        return complaintService.createComplaint(
                request,
                authentication.getName()
        );
    }

    // View my complaints
    @GetMapping("/my-complaints")
    public List<ComplaintResponse> getMyComplaints(
            Authentication authentication
    ) {
        return complaintService.getMyComplaints(
                authentication.getName()
        );
    }

    // Admin: View all complaints
    @GetMapping("/admin/all")
    public List<ComplaintResponse> getAllComplaints(
            Authentication authentication
    ) {
        return complaintService.getAllComplaints(
                authentication.getName()
        );
    }

    // Admin: Filter complaints by status
    @GetMapping("/admin/status/{status}")
    public List<ComplaintResponse> getComplaintsByStatus(
            @PathVariable ComplaintStatus status,
            Authentication authentication
    ) {
        return complaintService.getComplaintsByStatus(
                status,
                authentication.getName()
        );
    }

    // Admin: Update complaint status and remarks
    @PatchMapping("/admin/{complaintId}")
    public ComplaintResponse updateComplaint(
            @PathVariable Long complaintId,
            @Valid @RequestBody AdminComplaintUpdateRequest request,
            Authentication authentication
    ) {
        return complaintService.updateComplaint(
                complaintId,
                request,
                authentication.getName()
        );
    }
}
