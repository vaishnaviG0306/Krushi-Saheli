
package com.krushisaheli.marketplace.controller;

import com.krushisaheli.marketplace.dto.JobResponse;
import com.krushisaheli.marketplace.dto.UpdateJobRequest;
import com.krushisaheli.marketplace.service.JobManagementService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobManagementController {

    private final JobManagementService jobManagementService;

    public JobManagementController(
            JobManagementService jobManagementService) {
        this.jobManagementService = jobManagementService;
    }

    // Update an existing job
    @PutMapping("/{jobId}")
    public ResponseEntity<JobResponse> updateJob(
            @PathVariable Long jobId,
            @Valid @RequestBody UpdateJobRequest request,
            Authentication authentication) {

        JobResponse response = jobManagementService.updateJob(
                jobId,
                authentication.getName(),
                request
        );

        return ResponseEntity.ok(response);
    }

    // Close a job
    @PatchMapping("/{jobId}/close")
    public ResponseEntity<JobResponse> closeJob(
            @PathVariable Long jobId,
            Authentication authentication) {

        JobResponse response = jobManagementService.closeJob(
                jobId,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }

    // Cancel a job
    @PatchMapping("/{jobId}/cancel")
    public ResponseEntity<JobResponse> cancelJob(
            @PathVariable Long jobId,
            Authentication authentication) {

        JobResponse response = jobManagementService.cancelJob(
                jobId,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }
}
