
package com.krushisaheli.admin.controller;

import com.krushisaheli.admin.dto.AdminJobStatusRequest;
import com.krushisaheli.admin.service.AdminJobService;
import com.krushisaheli.marketplace.dto.JobResponse;
import com.krushisaheli.marketplace.enums.JobStatus;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/jobs")
@PreAuthorize("hasRole('ADMIN')")
public class AdminJobController {

    private final AdminJobService adminJobService;

    public AdminJobController(AdminJobService adminJobService) {
        this.adminJobService = adminJobService;
    }

    // Get all jobs
    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {

        return ResponseEntity.ok(adminJobService.getAllJobs());
    }

    // Get jobs by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<JobResponse>> getJobsByStatus(
            @PathVariable JobStatus status) {

        return ResponseEntity.ok(
                adminJobService.getJobsByStatus(status)
        );
    }

    // Get job by ID
    @GetMapping("/{jobId}")
    public ResponseEntity<JobResponse> getJobById(
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                adminJobService.getJobById(jobId)
        );
    }

    // Moderate job status
    @PatchMapping("/{jobId}/status")
    public ResponseEntity<JobResponse> updateJobStatus(
            @PathVariable Long jobId,
            @Valid @RequestBody AdminJobStatusRequest request) {

        return ResponseEntity.ok(
                adminJobService.updateJobStatus(
                        jobId,
                        request.status()
                )
        );
    }
}
