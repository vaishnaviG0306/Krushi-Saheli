
package com.krushisaheli.reporting.service;

import com.krushisaheli.employment.application.JobApplication;
import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.marketplace.enums.ApplicationStatus;

import com.krushisaheli.employment.completion.EmploymentCompletion;
import com.krushisaheli.employment.completion.EmploymentCompletionRepository;
import com.krushisaheli.employment.completion.EmploymentCompletionStatus;

import com.krushisaheli.employment.payment.Payment;
import com.krushisaheli.employment.payment.PaymentRepository;
import com.krushisaheli.employment.payment.PaymentStatus;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;

import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;

import com.krushisaheli.reporting.dto.AnalyticsResponse;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportingService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final EmploymentCompletionRepository completionRepository;
    private final PaymentRepository paymentRepository;

    public ReportingService(
            UserRepository userRepository,
            JobRepository jobRepository,
            JobApplicationRepository applicationRepository,
            EmploymentCompletionRepository completionRepository,
            PaymentRepository paymentRepository
    ) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.completionRepository = completionRepository;
        this.paymentRepository = paymentRepository;
    }

    // Generate platform analytics (Admin only)
    public AnalyticsResponse getPlatformAnalytics(String email) {

        User admin = userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() ->
                new IllegalArgumentException("User not found")
        );

        if (!admin.getRoles().contains(Role.ADMIN)) {
            throw new AccessDeniedException(
                    "Only administrators can view platform analytics"
            );
        }

        // User statistics
        List<User> users = userRepository.findAll();

        long totalUsers = users.size();

        long totalFarmers = users.stream()
                .filter(user -> user.getRoles().contains(Role.FARMER))
                .count();

        long totalWorkers = users.stream()
                .filter(user -> user.getRoles().contains(Role.WORKER))
                .count();

        long totalAdmins = users.stream()
                .filter(user -> user.getRoles().contains(Role.ADMIN))
                .count();

        long activeUsers = users.stream()
                .filter(User::isEnabled)
                .count();

        long inactiveUsers = totalUsers - activeUsers;

        // Job statistics
        List<Job> jobs = jobRepository.findAll();

        long totalJobs = jobs.size();

        long openJobs = countJobsByStatus(jobs, JobStatus.OPEN);
        long filledJobs = countJobsByStatus(jobs, JobStatus.FILLED);
        long closedJobs = countJobsByStatus(jobs, JobStatus.CLOSED);
        long cancelledJobs = countJobsByStatus(jobs, JobStatus.CANCELLED);

        // Application statistics
        List<JobApplication> applications =
                applicationRepository.findAll();

        long totalApplications = applications.size();

        long pendingApplications = countApplicationsByStatus(
                applications, ApplicationStatus.PENDING
        );

        long acceptedApplications = countApplicationsByStatus(
                applications, ApplicationStatus.ACCEPTED
        );

        long rejectedApplications = countApplicationsByStatus(
                applications, ApplicationStatus.REJECTED
        );

        long withdrawnApplications = countApplicationsByStatus(
                applications, ApplicationStatus.WITHDRAWN
        );

        // Employment completion statistics
        List<EmploymentCompletion> completions =
                completionRepository.findAll();

        long totalCompletions = completions.size();

        long completedEmployments = completions.stream()
                .filter(completion ->
                        completion.getStatus()
                                == EmploymentCompletionStatus.COMPLETED
                )
                .count();

        // Payment statistics
        List<Payment> payments = paymentRepository.findAll();

        long totalPayments = payments.size();

        long paidPayments = payments.stream()
                .filter(payment ->
                        payment.getStatus() == PaymentStatus.PAID
                )
                .count();

        long pendingPayments = payments.stream()
                .filter(payment ->
                        payment.getStatus() == PaymentStatus.PENDING
                )
                .count();

        return new AnalyticsResponse(
                totalUsers,
                totalFarmers,
                totalWorkers,
                totalAdmins,
                activeUsers,
                inactiveUsers,
                totalJobs,
                openJobs,
                filledJobs,
                closedJobs,
                cancelledJobs,
                totalApplications,
                pendingApplications,
                acceptedApplications,
                rejectedApplications,
                withdrawnApplications,
                totalCompletions,
                completedEmployments,
                totalPayments,
                paidPayments,
                pendingPayments
        );
    }

    // Count jobs by status
    private long countJobsByStatus(
            List<Job> jobs,
            JobStatus status
    ) {
        return jobs.stream()
                .filter(job -> job.getStatus() == status)
                .count();
    }

    // Count applications by status
    private long countApplicationsByStatus(
            List<JobApplication> applications,
            ApplicationStatus status
    ) {
        return applications.stream()
                .filter(application -> application.getStatus() == status)
                .count();
    }
}
