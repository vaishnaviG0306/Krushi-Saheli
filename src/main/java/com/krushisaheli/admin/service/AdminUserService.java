
package com.krushisaheli.admin.service;

import com.krushisaheli.admin.dto.AdminUserResponse;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final AdminActivityLogService activityLogService;

    public AdminUserService(
            UserRepository userRepository,
            AdminActivityLogService activityLogService) {

        this.userRepository = userRepository;
        this.activityLogService = activityLogService;
    }

    // Get all registered users
    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get users by role
    @Transactional(readOnly = true)
    public List<AdminUserResponse> getUsersByRole(Role role) {

        return userRepository.findAll()
                .stream()
                .filter(user -> user.getRoles().contains(role))
                .map(this::mapToResponse)
                .toList();
    }

    // Get user by ID
    @Transactional(readOnly = true)
    public AdminUserResponse getUserById(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        return mapToResponse(user);
    }

    // Activate or deactivate user account
    @Transactional
    public AdminUserResponse updateUserStatus(
            Long userId,
            Boolean enabled) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (user.getRoles().contains(Role.ADMIN)) {
            throw new IllegalArgumentException(
                    "Admin accounts cannot be modified through this operation");
        }

        boolean previousStatus = user.isEnabled();

        if (previousStatus != enabled) {

            user.setEnabled(enabled);

            User updatedUser = userRepository.save(user);

            String action = enabled
                    ? "USER_ACTIVATED"
                    : "USER_DEACTIVATED";

            String description = enabled
                    ? "Activated account of " + user.getFullName()
                    : "Deactivated account of " + user.getFullName();

            activityLogService.logActivity(
                    action,
                    "USER",
                    user.getId(),
                    description
            );

            return mapToResponse(updatedUser);
        }

        return mapToResponse(user);
    }

    // Convert User entity into response DTO
    private AdminUserResponse mapToResponse(User user) {

        return new AdminUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.isEnabled(),
                user.getRoles(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
