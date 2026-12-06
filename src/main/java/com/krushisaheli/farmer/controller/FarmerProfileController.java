
package com.krushisaheli.farmer.controller;
import com.krushisaheli.farmer.dto.FarmerProfileResponse;
import com.krushisaheli.farmer.dto.FarmerProfileRequest;
import com.krushisaheli.farmer.service.FarmerProfileService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/farmers/profile")
public class FarmerProfileController {

    private final FarmerProfileService farmerProfileService;

    public FarmerProfileController(
            FarmerProfileService farmerProfileService) {

        this.farmerProfileService = farmerProfileService;
    }

    // Update the authenticated farmer's profile
    @PutMapping
    public ResponseEntity<Map<String, String>> updateProfile(
            @Valid @RequestBody FarmerProfileRequest request,
            Authentication authentication) {

        farmerProfileService.updateProfile(
                authentication.getName(),
                request
        );

        return ResponseEntity.ok(
                Map.of("message", "Farmer profile updated successfully")
        );
    }

    // Get the authenticated farmer's profile
    @GetMapping
    public ResponseEntity<FarmerProfileResponse> getProfile(
            Authentication authentication) {

        FarmerProfileResponse response =
                farmerProfileService.getProfile(
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

}
