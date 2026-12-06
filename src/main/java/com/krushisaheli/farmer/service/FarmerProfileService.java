
package com.krushisaheli.farmer.service;
import com.krushisaheli.farmer.dto.FarmerProfileResponse;
import com.krushisaheli.farmer.dto.FarmerProfileRequest;
import com.krushisaheli.farmer.entity.FarmerProfile;
import com.krushisaheli.farmer.repository.FarmerProfileRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FarmerProfileService {

    private final FarmerProfileRepository farmerProfileRepository;
    private final UserRepository userRepository;

    public FarmerProfileService(
            FarmerProfileRepository farmerProfileRepository,
            UserRepository userRepository) {

        this.farmerProfileRepository = farmerProfileRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void updateProfile(
            String email,
            FarmerProfileRequest request) {

        // Find the authenticated user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        // Ensure that the user has the FARMER role
        if (!user.getRoles().contains(Role.FARMER)) {
            throw new IllegalArgumentException(
                    "Only farmers can update farmer profiles");
        }

        // Find the farmer's existing profile
        FarmerProfile profile = farmerProfileRepository
                .findByUser_Id(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Farmer profile not found"));

        // Update profile information
        profile.setFarmName(request.getFarmName());
        profile.setFarmAddress(request.getFarmAddress());
        profile.setVillage(request.getVillage());
        profile.setDistrict(request.getDistrict());
        profile.setState(request.getState());
        profile.setPinCode(request.getPinCode());

        // JPA automatically detects and persists these changes
        // when the transaction commits.
    }

    // Get the authenticated farmer's profile
    @Transactional(readOnly = true)
    public FarmerProfileResponse getProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!user.getRoles().contains(Role.FARMER)) {
            throw new IllegalArgumentException(
                    "Only farmers can access farmer profiles");
        }

        FarmerProfile profile = farmerProfileRepository
                .findByUser_Id(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Farmer profile not found"));

        return new FarmerProfileResponse(
                profile.getId(),
                profile.getFarmName(),
                profile.getFarmAddress(),
                profile.getVillage(),
                profile.getDistrict(),
                profile.getState(),
                profile.getPinCode(),
                profile.getCreatedAt()
        );
    }

}
