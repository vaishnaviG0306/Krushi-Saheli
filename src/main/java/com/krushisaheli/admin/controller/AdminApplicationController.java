
package com.krushisaheli.admin.controller;

import com.krushisaheli.admin.dto.AdminApplicationResponse;
import com.krushisaheli.admin.service.AdminApplicationService;
import com.krushisaheli.marketplace.enums.ApplicationStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/applications")
@PreAuthorize("hasRole('ADMIN')")
public class AdminApplicationController {

    private final AdminApplicationService adminApplicationService;

    public AdminApplicationController(
            AdminApplicationService adminApplicationService) {
        this.adminApplicationService = adminApplicationService;
    }

    // Get all applications across the platform
    @GetMapping
    public ResponseEntity<List<AdminApplicationResponse>>
    getAllApplications() {

        return ResponseEntity.ok(
                adminApplicationService.getAllApplications()
        );
    }

    // Get applications by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<AdminApplicationResponse>>
    getApplicationsByStatus(
            @PathVariable ApplicationStatus status) {

        return ResponseEntity.ok(
                adminApplicationService.getApplicationsByStatus(status)
        );
    }

    // Get a particular application
    @GetMapping("/{applicationId}")
    public ResponseEntity<AdminApplicationResponse>
    getApplicationById(
            @PathVariable Long applicationId) {

        return ResponseEntity.ok(
                adminApplicationService.getApplicationById(applicationId)
        );
    }
}
