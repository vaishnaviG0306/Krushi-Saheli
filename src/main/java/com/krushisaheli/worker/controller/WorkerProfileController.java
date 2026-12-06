
package com.krushisaheli.worker.controller;

import com.krushisaheli.worker.dto.WorkerProfileRequest;
import com.krushisaheli.worker.dto.WorkerProfileResponse;
import com.krushisaheli.worker.service.WorkerProfileService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/workers/profile")
public class WorkerProfileController {

    private final WorkerProfileService workerProfileService;

    public WorkerProfileController(
            WorkerProfileService workerProfileService) {
        this.workerProfileService = workerProfileService;
    }

    // Update worker profile
    @PutMapping
    public ResponseEntity<Map<String, String>> updateProfile(
            @Valid @RequestBody WorkerProfileRequest request,
            Authentication authentication) {

        workerProfileService.updateProfile(
                authentication.getName(),
                request
        );

        return ResponseEntity.ok(
                Map.of("message", "Worker profile updated successfully")
        );
    }

    // Get worker profile
    @GetMapping
    public ResponseEntity<WorkerProfileResponse> getProfile(
            Authentication authentication) {

        WorkerProfileResponse response =
                workerProfileService.getProfile(
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
