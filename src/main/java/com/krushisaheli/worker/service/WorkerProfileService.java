
package com.krushisaheli.worker.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.worker.dto.WorkerProfileRequest;
import com.krushisaheli.worker.dto.WorkerProfileResponse;
import com.krushisaheli.worker.entity.WorkerProfile;
import com.krushisaheli.worker.repository.WorkerProfileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkerProfileService {

    private final WorkerProfileRepository workerProfileRepository;
    private final UserRepository userRepository;

    public WorkerProfileService(
            WorkerProfileRepository workerProfileRepository,
            UserRepository userRepository) {

        this.workerProfileRepository = workerProfileRepository;
        this.userRepository = userRepository;
    }

    // Update worker profile
    @Transactional
    public void updateProfile(
            String email,
            WorkerProfileRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!user.getRoles().contains(Role.WORKER)) {
            throw new IllegalArgumentException(
                    "Only workers can update worker profiles");
        }

        WorkerProfile profile = workerProfileRepository
                .findByUser_Id(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Worker profile not found"));

        profile.setAddress(request.getAddress());
        profile.setVillage(request.getVillage());
        profile.setDistrict(request.getDistrict());
        profile.setState(request.getState());
        profile.setPinCode(request.getPinCode());
        profile.setExperience(request.getExperience());
    }

    // Retrieve worker profile
    @Transactional(readOnly = true)
    public WorkerProfileResponse getProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!user.getRoles().contains(Role.WORKER)) {
            throw new IllegalArgumentException(
                    "Only workers can access worker profiles");
        }

        WorkerProfile profile = workerProfileRepository
                .findByUser_Id(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Worker profile not found"));

        return new WorkerProfileResponse(
                profile.getId(),
                profile.getAddress(),
                profile.getVillage(),
                profile.getDistrict(),
                profile.getState(),
                profile.getPinCode(),
                profile.getExperience(),
                profile.isAvailable(),
                profile.getCreatedAt()
        );
    }
}
