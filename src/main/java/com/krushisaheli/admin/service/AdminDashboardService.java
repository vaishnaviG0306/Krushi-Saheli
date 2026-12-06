
package com.krushisaheli.admin.service;

import com.krushisaheli.admin.dto.AdminDashboardResponse;
import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;

    public AdminDashboardService(
            UserRepository userRepository,
            JobRepository jobRepository,
            JobApplicationRepository jobApplicationRepository) {

        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.jobApplicationRepository = jobApplicationRepository;
    }

    // Calculate platform statistics for admin dashboard
    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboardStatistics() {

        List<User> users = userRepository.findAll();

        long totalUsers = users.size();

        long totalFarmers = users.stream()
                .filter(user -> user.getRoles().contains(Role.FARMER))
                .count();

        long totalWorkers = users.stream()
                .filter(user -> user.getRoles().contains(Role.WORKER))
                .count();

        long activeUsers = users.stream()
                .filter(User::isEnabled)
                .count();

        long inactiveUsers = users.stream()
                .filter(user -> !user.isEnabled())
                .count();

        long totalJobs = jobRepository.count();

        long openJobs = jobRepository.findByStatus(JobStatus.OPEN).size();

        long filledJobs = jobRepository.findByStatus(JobStatus.FILLED).size();

        long closedJobs = jobRepository.findByStatus(JobStatus.CLOSED).size();

        long cancelledJobs = jobRepository.findByStatus(JobStatus.CANCELLED).size();

        long totalApplications = jobApplicationRepository.count();

        return new AdminDashboardResponse(
                totalUsers,
                totalFarmers,
                totalWorkers,
                activeUsers,
                inactiveUsers,
                totalJobs,
                openJobs,
                filledJobs,
                closedJobs,
                cancelledJobs,
                totalApplications
        );
    }
}
