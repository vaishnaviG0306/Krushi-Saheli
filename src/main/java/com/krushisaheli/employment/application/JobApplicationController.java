
package com.krushisaheli.employment.application;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/applications")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    public JobApplicationController(
            JobApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // Worker applies for an agricultural job
    @PostMapping("/jobs/{jobId}")
    public ResponseEntity<ApplicationResponse> applyForJob(
            @PathVariable Long jobId,
            @Valid @RequestBody ApplyJobRequest request,
            Authentication authentication) {

        ApplicationResponse response =
                applicationService.applyForJob(
                        jobId,
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    // Worker views their own applications
    @GetMapping("/my-applications")
    public ResponseEntity<java.util.List<ApplicationResponse>> getMyApplications(
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getMyApplications(
                        authentication.getName()
                )
        );
    }
    // Worker withdraws their pending application
    @PatchMapping("/{applicationId}/withdraw")
    public ResponseEntity<ApplicationResponse> withdrawApplication(
            @PathVariable Long applicationId,
            Authentication authentication) {

        ApplicationResponse response =
                applicationService.withdrawApplication(
                        applicationId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
    // Farmer views applicants for their own job
    @GetMapping("/jobs/{jobId}/applicants")
    public ResponseEntity<java.util.List<ApplicationResponse>> getApplicantsForJob(
            @PathVariable Long jobId,
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getApplicantsForJob(
                        jobId,
                        authentication.getName()
                )
        );
    }

    // Farmer accepts a worker's application
    @PatchMapping("/jobs/{jobId}/{applicationId}/accept")
    public ResponseEntity<ApplicationResponse> acceptApplication(
            @PathVariable Long jobId,
            @PathVariable Long applicationId,
            Authentication authentication) {

        ApplicationResponse response =
                applicationService.acceptApplication(
                        jobId,
                        applicationId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    // Farmer rejects a worker's application
    @PatchMapping("/jobs/{jobId}/{applicationId}/reject")
    public ResponseEntity<ApplicationResponse> rejectApplication(
            @PathVariable Long jobId,
            @PathVariable Long applicationId,
            Authentication authentication) {

        ApplicationResponse response =
                applicationService.rejectApplication(
                        jobId,
                        applicationId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

}
