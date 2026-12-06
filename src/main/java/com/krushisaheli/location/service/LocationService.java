
package com.krushisaheli.location.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.location.dto.LocationRequest;
import com.krushisaheli.location.dto.LocationResponse;
import com.krushisaheli.location.entity.Location;
import com.krushisaheli.location.repository.LocationRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LocationService {

    private final LocationRepository locationRepository;
    private final UserRepository userRepository;

    public LocationService(
            LocationRepository locationRepository,
            UserRepository userRepository
    ) {
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
    }

    // Add a new location (Admin only)
    public LocationResponse createLocation(
            LocationRequest request,
            String email
    ) {
        User admin = getUserByEmail(email);
        requireAdmin(admin);

        boolean alreadyExists =
                locationRepository
                        .existsByVillageIgnoreCaseAndDistrictIgnoreCaseAndStateIgnoreCaseAndPinCode(
                                request.village().trim(),
                                request.district().trim(),
                                request.state().trim(),
                                request.pinCode().trim()
                        );

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "This location already exists"
            );
        }

        Location location = new Location();

        location.setVillage(request.village().trim());
        location.setDistrict(request.district().trim());
        location.setState(request.state().trim());
        location.setPinCode(request.pinCode().trim());
        location.setLatitude(request.latitude());
        location.setLongitude(request.longitude());
        location.setActive(true);

        return mapToResponse(locationRepository.save(location));
    }

    // Search locations by village
    @Transactional(readOnly = true)
    public List<LocationResponse> searchByVillage(String village) {

        return locationRepository
                .findByVillageContainingIgnoreCaseAndActiveTrue(village.trim())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Search locations by district
    @Transactional(readOnly = true)
    public List<LocationResponse> searchByDistrict(String district) {

        return locationRepository
                .findByDistrictIgnoreCaseAndActiveTrue(district.trim())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Search locations by state
    @Transactional(readOnly = true)
    public List<LocationResponse> searchByState(String state) {

        return locationRepository
                .findByStateIgnoreCaseAndActiveTrue(state.trim())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Search locations by PIN code
    @Transactional(readOnly = true)
    public List<LocationResponse> searchByPinCode(String pinCode) {

        return locationRepository
                .findByPinCodeAndActiveTrue(pinCode.trim())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Search locations by district and state
    @Transactional(readOnly = true)
    public List<LocationResponse> searchByDistrictAndState(
            String district,
            String state
    ) {
        return locationRepository
                .findByDistrictIgnoreCaseAndStateIgnoreCaseAndActiveTrue(
                        district.trim(),
                        state.trim()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get location by ID
    @Transactional(readOnly = true)
    public LocationResponse getLocationById(Long locationId) {

        Location location = locationRepository
                .findByIdAndActiveTrue(locationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Location not found")
                );

        return mapToResponse(location);
    }

    // Deactivate a location (Admin only)
    public LocationResponse deactivateLocation(
            Long locationId,
            String email
    ) {
        User admin = getUserByEmail(email);
        requireAdmin(admin);

        Location location = locationRepository
                .findByIdAndActiveTrue(locationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Location not found")
                );

        location.setActive(false);

        return mapToResponse(location);
    }

    // Get user by email
    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );
    }

    // Verify admin role
    private void requireAdmin(User user) {

        if (!user.getRoles().contains(Role.ADMIN)) {
            throw new AccessDeniedException(
                    "Only administrators can manage locations"
            );
        }
    }

    // Convert entity to response DTO
    private LocationResponse mapToResponse(Location location) {

        return new LocationResponse(
                location.getId(),
                location.getVillage(),
                location.getDistrict(),
                location.getState(),
                location.getPinCode(),
                location.getLatitude(),
                location.getLongitude(),
                location.isActive(),
                location.getCreatedAt(),
                location.getUpdatedAt()
        );
    }
}
