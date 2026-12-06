
package com.krushisaheli.location.controller;

import com.krushisaheli.location.dto.LocationRequest;
import com.krushisaheli.location.dto.LocationResponse;
import com.krushisaheli.location.service.LocationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    // Admin: Add a new location
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LocationResponse createLocation(
            @Valid @RequestBody LocationRequest request,
            Authentication authentication
    ) {
        return locationService.createLocation(
                request,
                authentication.getName()
        );
    }

    // Search locations by village
    @GetMapping("/search/village")
    public List<LocationResponse> searchByVillage(
            @RequestParam String village
    ) {
        return locationService.searchByVillage(village);
    }

    // Search locations by district
    @GetMapping("/search/district")
    public List<LocationResponse> searchByDistrict(
            @RequestParam String district
    ) {
        return locationService.searchByDistrict(district);
    }

    // Search locations by state
    @GetMapping("/search/state")
    public List<LocationResponse> searchByState(
            @RequestParam String state
    ) {
        return locationService.searchByState(state);
    }

    // Search locations by PIN code
    @GetMapping("/search/pincode")
    public List<LocationResponse> searchByPinCode(
            @RequestParam String pinCode
    ) {
        return locationService.searchByPinCode(pinCode);
    }

    // Search by district and state
    @GetMapping("/search")
    public List<LocationResponse> searchByDistrictAndState(
            @RequestParam String district,
            @RequestParam String state
    ) {
        return locationService.searchByDistrictAndState(
                district,
                state
        );
    }

    // Get location by ID
    @GetMapping("/{locationId}")
    public LocationResponse getLocationById(
            @PathVariable Long locationId
    ) {
        return locationService.getLocationById(locationId);
    }

    // Admin: Deactivate a location
    @PatchMapping("/{locationId}/deactivate")
    public LocationResponse deactivateLocation(
            @PathVariable Long locationId,
            Authentication authentication
    ) {
        return locationService.deactivateLocation(
                locationId,
                authentication.getName()
        );
    }
}
