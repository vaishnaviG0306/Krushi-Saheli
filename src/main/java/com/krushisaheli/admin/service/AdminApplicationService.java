
package com.krushisaheli.admin.service;

import com.krushisaheli.admin.dto.AdminApplicationResponse;
import com.krushisaheli.employment.application.JobApplication;
import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.marketplace.enums.ApplicationStatus;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminApplicationService {

    private final JobApplicationRepository applicationRepository;

    public AdminApplicationService(
            JobApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    // View all applications across the platform
    @Transactional(readOnly = true)
    public List<AdminApplicationResponse> getAllApplications() {

        return applicationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // View applications by status
    @Transactional(readOnly = true)
    public List<AdminApplicationResponse> getApplicationsByStatus(
            ApplicationStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Application status is required");
        }

        return applicationRepository.findByStatusOrderByAppliedAtDesc(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // View a particular application
    @Transactional(readOnly = true)
    public AdminApplicationResponse getApplicationById(Long applicationId) {

        JobApplication application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Application not found"));

        return mapToResponse(application);
    }

    // Convert application entity into Admin response DTO
    private AdminApplicationResponse mapToResponse(
            JobApplication application) {

        return new AdminApplicationResponse(
                application.getId(),

                application.getJob().getId(),
                application.getJob().getTitle(),

                application.getJob().getFarmer().getId(),
                application.getJob().getFarmer().getFullName(),

                application.getWorker().getId(),
                application.getWorker().getFullName(),

                application.getStatus(),

                application.getCoverMessage(),

                application.getAppliedAt(),
                application.getUpdatedAt()
        );
    }
}
