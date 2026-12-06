
package com.krushisaheli.admin.service;

import com.krushisaheli.admin.dto.AdminAnalyticsResponse;
import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.employment.completion.EmploymentCompletionRepository;
import com.krushisaheli.employment.completion.EmploymentCompletionStatus;
import com.krushisaheli.employment.payment.Payment;
import com.krushisaheli.employment.payment.PaymentRepository;
import com.krushisaheli.employment.payment.PaymentStatus;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.enums.ApplicationStatus;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AdminAnalyticsService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final EmploymentCompletionRepository completionRepository;
    private final PaymentRepository paymentRepository;

    public AdminAnalyticsService(
            UserRepository userRepository,
            JobRepository jobRepository,
            JobApplicationRepository applicationRepository,
            EmploymentCompletionRepository completionRepository,
            PaymentRepository paymentRepository) {

        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.completionRepository = completionRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public AdminAnalyticsResponse getAnalytics() {

        // User analytics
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

        // Job analytics
        long totalJobs = jobRepository.count();
        long openJobs = jobRepository.findByStatus(JobStatus.OPEN).size();
        long filledJobs = jobRepository.findByStatus(JobStatus.FILLED).size();
        long closedJobs = jobRepository.findByStatus(JobStatus.CLOSED).size();
        long cancelledJobs = jobRepository.findByStatus(JobStatus.CANCELLED).size();

        // Application analytics
        long totalApplications = applicationRepository.count();

        long pendingApplications =
                applicationRepository.countByStatus(ApplicationStatus.PENDING);

        long acceptedApplications =
                applicationRepository.countByStatus(ApplicationStatus.ACCEPTED);

        long rejectedApplications =
                applicationRepository.countByStatus(ApplicationStatus.REJECTED);

        long withdrawnApplications =
                applicationRepository.countByStatus(ApplicationStatus.WITHDRAWN);

        // Employment analytics
        long totalEmployments = completionRepository.count();

        long inProgressEmployments =
                completionRepository.countByStatus(
                        EmploymentCompletionStatus.IN_PROGRESS
                );

        long farmerConfirmedEmployments =
                completionRepository.countByStatus(
                        EmploymentCompletionStatus.FARMER_CONFIRMED
                );

        long workerConfirmedEmployments =
                completionRepository.countByStatus(
                        EmploymentCompletionStatus.WORKER_CONFIRMED
                );

        long completedEmployments =
                completionRepository.countByStatus(
                        EmploymentCompletionStatus.COMPLETED
                );

        // Payment analytics
        List<Payment> payments = paymentRepository.findAll();

        long totalPayments = payments.size();

        BigDecimal totalPaymentAmount = BigDecimal.ZERO;
        BigDecimal paidPaymentAmount = BigDecimal.ZERO;
        BigDecimal pendingPaymentAmount = BigDecimal.ZERO;

        long paidPayments = 0;
        long pendingPayments = 0;

        for (Payment payment : payments) {

            BigDecimal amount = payment.getAmount() != null
                    ? payment.getAmount()
                    : BigDecimal.ZERO;

            totalPaymentAmount = totalPaymentAmount.add(amount);

            if (payment.getStatus() == PaymentStatus.PAID) {
                paidPayments++;
                paidPaymentAmount = paidPaymentAmount.add(amount);
            } else if (payment.getStatus() == PaymentStatus.PENDING) {
                pendingPayments++;
                pendingPaymentAmount = pendingPaymentAmount.add(amount);
            }
        }

        return new AdminAnalyticsResponse(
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

                totalApplications,
                pendingApplications,
                acceptedApplications,
                rejectedApplications,
                withdrawnApplications,

                totalEmployments,
                inProgressEmployments,
                farmerConfirmedEmployments,
                workerConfirmedEmployments,
                completedEmployments,

                totalPayments,
                paidPayments,
                pendingPayments,
                totalPaymentAmount,
                paidPaymentAmount,
                pendingPaymentAmount
        );
    }
}
