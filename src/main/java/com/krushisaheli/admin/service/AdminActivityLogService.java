
package com.krushisaheli.admin.service;

import com.krushisaheli.admin.dto.AdminActivityLogResponse;
import com.krushisaheli.admin.entity.AdminActivityLog;
import com.krushisaheli.admin.repository.AdminActivityLogRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminActivityLogService {

    private final AdminActivityLogRepository activityLogRepository;
    private final UserRepository userRepository;

    public AdminActivityLogService(
            AdminActivityLogRepository activityLogRepository,
            UserRepository userRepository) {

        this.activityLogRepository = activityLogRepository;
        this.userRepository = userRepository;
    }

    // Record an activity performed by the authenticated Admin
    @Transactional
    public void logActivity(
            String action,
            String targetType,
            Long targetId,
            String description) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null) {

            throw new IllegalStateException(
                    "Authenticated Admin not found");
        }

        String email = authentication.getName();

        User admin = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Admin account not found"));

        if (!admin.getRoles().contains(Role.ADMIN)) {
            throw new IllegalStateException(
                    "Only Admin users can create Admin activity logs");
        }

        AdminActivityLog activityLog = new AdminActivityLog();

        activityLog.setAdmin(admin);
        activityLog.setAction(action);
        activityLog.setTargetType(targetType);
        activityLog.setTargetId(targetId);
        activityLog.setDescription(description);

        activityLogRepository.save(activityLog);
    }

    // Retrieve all activities, newest first
    @Transactional(readOnly = true)
    public List<AdminActivityLogResponse> getAllActivities() {

        return activityLogRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Convert entity into response DTO
    private AdminActivityLogResponse mapToResponse(
            AdminActivityLog activityLog) {

        User admin = activityLog.getAdmin();

        return new AdminActivityLogResponse(
                activityLog.getId(),
                admin.getId(),
                admin.getFullName(),
                admin.getEmail(),
                activityLog.getAction(),
                activityLog.getTargetType(),
                activityLog.getTargetId(),
                activityLog.getDescription(),
                activityLog.getCreatedAt()
        );
    }
}
