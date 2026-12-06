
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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminAnalyticsServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private JobApplicationRepository applicationRepository;

    @Mock
    private EmploymentCompletionRepository completionRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private AdminAnalyticsService adminAnalyticsService;

    @Test
    void getAnalytics_shouldReturnCorrectAnalyticsForAllCategories() {

        // Arrange: users
        User farmer = createUser(Set.of(Role.FARMER), true);
        User worker = createUser(Set.of(Role.WORKER), false);
        User farmerAndWorker = createUser(
                Set.of(Role.FARMER, Role.WORKER),
                true
        );
        User admin = createUser(Set.of(Role.ADMIN), true);

        List<User> users = List.of(
                farmer,
                worker,
                farmerAndWorker,
                admin
        );

        // Arrange: jobs
        long[] jobCounts = {20, 8, 5, 4, 3};

        // Arrange: applications
        long[] applicationCounts = {30, 10, 12, 5, 3};

        // Arrange: employments
        long[] employmentCounts = {15, 3, 4, 2, 6};

        // Arrange: payments
        List<Payment> payments = List.of(
                createPayment("100.00", PaymentStatus.PAID),
                createPayment("40.00", PaymentStatus.PENDING),
                createPayment("25.00", PaymentStatus.PAID),
                createPayment("15.00", PaymentStatus.PENDING)
        );

        stubRepositories(
                users,
                jobCounts,
                applicationCounts,
                employmentCounts,
                payments
        );

        // Act
        AdminAnalyticsResponse response =
                adminAnalyticsService.getAnalytics();

        // Assert
        assertAll(
                // User analytics
                () -> assertEquals(4L, response.totalUsers()),
                () -> assertEquals(2L, response.totalFarmers()),
                () -> assertEquals(2L, response.totalWorkers()),
                () -> assertEquals(3L, response.activeUsers()),
                () -> assertEquals(1L, response.inactiveUsers()),

                // Job analytics
                () -> assertEquals(20L, response.totalJobs()),
                () -> assertEquals(8L, response.openJobs()),
                () -> assertEquals(5L, response.filledJobs()),
                () -> assertEquals(4L, response.closedJobs()),
                () -> assertEquals(3L, response.cancelledJobs()),

                // Application analytics
                () -> assertEquals(30L, response.totalApplications()),
                () -> assertEquals(10L, response.pendingApplications()),
                () -> assertEquals(12L, response.acceptedApplications()),
                () -> assertEquals(5L, response.rejectedApplications()),
                () -> assertEquals(3L, response.withdrawnApplications()),

                // Employment analytics
                () -> assertEquals(15L, response.totalEmployments()),
                () -> assertEquals(3L, response.inProgressEmployments()),
                () -> assertEquals(4L, response.farmerConfirmedEmployments()),
                () -> assertEquals(2L, response.workerConfirmedEmployments()),
                () -> assertEquals(6L, response.completedEmployments()),

                // Payment analytics
                () -> assertEquals(4L, response.totalPayments()),
                () -> assertEquals(2L, response.paidPayments()),
                () -> assertEquals(2L, response.pendingPayments()),

                () -> assertEquals(
                        new BigDecimal("180.00"),
                        response.totalPaymentAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("125.00"),
                        response.paidPaymentAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("55.00"),
                        response.pendingPaymentAmount()
                )
        );
    }

    @Test
    void getAnalytics_shouldReturnZeroValuesWhenRepositoriesAreEmpty() {

        // Arrange
        stubRepositories(
                List.of(),
                new long[]{0, 0, 0, 0, 0},
                new long[]{0, 0, 0, 0, 0},
                new long[]{0, 0, 0, 0, 0},
                List.of()
        );

        // Act
        AdminAnalyticsResponse response =
                adminAnalyticsService.getAnalytics();

        // Assert
        assertAll(
                // User analytics
                () -> assertEquals(0L, response.totalUsers()),
                () -> assertEquals(0L, response.totalFarmers()),
                () -> assertEquals(0L, response.totalWorkers()),
                () -> assertEquals(0L, response.activeUsers()),
                () -> assertEquals(0L, response.inactiveUsers()),

                // Job analytics
                () -> assertEquals(0L, response.totalJobs()),
                () -> assertEquals(0L, response.openJobs()),
                () -> assertEquals(0L, response.filledJobs()),
                () -> assertEquals(0L, response.closedJobs()),
                () -> assertEquals(0L, response.cancelledJobs()),

                // Application analytics
                () -> assertEquals(0L, response.totalApplications()),
                () -> assertEquals(0L, response.pendingApplications()),
                () -> assertEquals(0L, response.acceptedApplications()),
                () -> assertEquals(0L, response.rejectedApplications()),
                () -> assertEquals(0L, response.withdrawnApplications()),

                // Employment analytics
                () -> assertEquals(0L, response.totalEmployments()),
                () -> assertEquals(0L, response.inProgressEmployments()),
                () -> assertEquals(0L, response.farmerConfirmedEmployments()),
                () -> assertEquals(0L, response.workerConfirmedEmployments()),
                () -> assertEquals(0L, response.completedEmployments()),

                // Payment analytics
                () -> assertEquals(0L, response.totalPayments()),
                () -> assertEquals(0L, response.paidPayments()),
                () -> assertEquals(0L, response.pendingPayments()),

                () -> assertEquals(
                        BigDecimal.ZERO,
                        response.totalPaymentAmount()
                ),
                () -> assertEquals(
                        BigDecimal.ZERO,
                        response.paidPaymentAmount()
                ),
                () -> assertEquals(
                        BigDecimal.ZERO,
                        response.pendingPaymentAmount()
                )
        );
    }

    @Test
    void getAnalytics_shouldHandleNullPaymentAmountsAndNullStatuses() {

        // Arrange
        List<Payment> payments = List.of(
                createPayment(null, PaymentStatus.PAID),
                createPayment("50.00", PaymentStatus.PENDING),
                createPayment("20.00", null)
        );

        stubRepositories(
                List.of(),
                new long[]{0, 0, 0, 0, 0},
                new long[]{0, 0, 0, 0, 0},
                new long[]{0, 0, 0, 0, 0},
                payments
        );

        // Act
        AdminAnalyticsResponse response =
                adminAnalyticsService.getAnalytics();

        // Assert
        assertAll(
                () -> assertEquals(3L, response.totalPayments()),
                () -> assertEquals(1L, response.paidPayments()),
                () -> assertEquals(1L, response.pendingPayments()),

                () -> assertEquals(
                        new BigDecimal("70.00"),
                        response.totalPaymentAmount()
                ),
                () -> assertEquals(
                        BigDecimal.ZERO,
                        response.paidPaymentAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("50.00"),
                        response.pendingPaymentAmount()
                )
        );
    }

    private void stubRepositories(
            List<User> users,
            long[] jobCounts,
            long[] applicationCounts,
            long[] employmentCounts,
            List<Payment> payments) {

        // User repository
        when(userRepository.findAll()).thenReturn(users);

        // Job repository
        when(jobRepository.count()).thenReturn(jobCounts[0]);

        when(jobRepository.findByStatus(JobStatus.OPEN))
                .thenReturn(Collections.nCopies((int) jobCounts[1], null));

        when(jobRepository.findByStatus(JobStatus.FILLED))
                .thenReturn(Collections.nCopies((int) jobCounts[2], null));

        when(jobRepository.findByStatus(JobStatus.CLOSED))
                .thenReturn(Collections.nCopies((int) jobCounts[3], null));

        when(jobRepository.findByStatus(JobStatus.CANCELLED))
                .thenReturn(Collections.nCopies((int) jobCounts[4], null));

        // Application repository
        when(applicationRepository.count())
                .thenReturn(applicationCounts[0]);

        when(applicationRepository.countByStatus(ApplicationStatus.PENDING))
                .thenReturn(applicationCounts[1]);

        when(applicationRepository.countByStatus(ApplicationStatus.ACCEPTED))
                .thenReturn(applicationCounts[2]);

        when(applicationRepository.countByStatus(ApplicationStatus.REJECTED))
                .thenReturn(applicationCounts[3]);

        when(applicationRepository.countByStatus(ApplicationStatus.WITHDRAWN))
                .thenReturn(applicationCounts[4]);

        // Employment repository
        when(completionRepository.count())
                .thenReturn(employmentCounts[0]);

        when(completionRepository.countByStatus(
                EmploymentCompletionStatus.IN_PROGRESS
        )).thenReturn(employmentCounts[1]);

        when(completionRepository.countByStatus(
                EmploymentCompletionStatus.FARMER_CONFIRMED
        )).thenReturn(employmentCounts[2]);

        when(completionRepository.countByStatus(
                EmploymentCompletionStatus.WORKER_CONFIRMED
        )).thenReturn(employmentCounts[3]);

        when(completionRepository.countByStatus(
                EmploymentCompletionStatus.COMPLETED
        )).thenReturn(employmentCounts[4]);

        // Payment repository
        when(paymentRepository.findAll()).thenReturn(payments);
    }

    private User createUser(Set<Role> roles, boolean enabled) {

        User user = new User();
        user.setRoles(roles);
        user.setEnabled(enabled);

        return user;
    }

    private Payment createPayment(
            String amount,
            PaymentStatus status) {

        Payment payment = new Payment();

        payment.setAmount(
                amount == null ? null : new BigDecimal(amount)
        );

        payment.setStatus(status);

        return payment;
    }
}
