
package com.krushisaheli.reporting.service;

import com.krushisaheli.employment.application.JobApplication;
import com.krushisaheli.employment.application.JobApplicationRepository;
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
import com.krushisaheli.marketplace.enums.ApplicationStatus;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;
import com.krushisaheli.reporting.dto.AnalyticsResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportingServiceTest {

    private static final String ADMIN_EMAIL = "admin@example.com";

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
    private ReportingService reportingService;

    private User mockUser(Role role, boolean enabled) {
        User user = mock(User.class);

        when(user.getRoles()).thenReturn(Set.of(role));
        when(user.isEnabled()).thenReturn(enabled);

        return user;
    }

    private void authenticateAdmin() {
        User admin = mock(User.class);

        when(userRepository.findByEmail(ADMIN_EMAIL))
                .thenReturn(Optional.of(admin));

        when(admin.getRoles()).thenReturn(Set.of(Role.ADMIN));
    }

    private void mockEmptyPlatformData() {
        when(userRepository.findAll()).thenReturn(List.of());
        when(jobRepository.findAll()).thenReturn(List.of());
        when(applicationRepository.findAll()).thenReturn(List.of());
        when(completionRepository.findAll()).thenReturn(List.of());
        when(paymentRepository.findAll()).thenReturn(List.of());
    }

    // ---------------------------------------------------------
    // COMPLETE PLATFORM ANALYTICS
    // ---------------------------------------------------------

    @Test
    void getPlatformAnalyticsReturnsCorrectStatistics() {

        authenticateAdmin();

        // Users: 2 farmers, 2 workers, 1 admin.
        // Three active and two inactive users.
        User farmer1 = mockUser(Role.FARMER, true);
        User farmer2 = mockUser(Role.FARMER, false);
        User worker1 = mockUser(Role.WORKER, true);
        User worker2 = mockUser(Role.WORKER, false);
        User admin = mockUser(Role.ADMIN, true);

        when(userRepository.findAll())
                .thenReturn(List.of(
                        farmer1,
                        farmer2,
                        worker1,
                        worker2,
                        admin
                ));

        // Jobs: two open, one filled, one closed, one cancelled.
        Job openJob1 = mock(Job.class);
        Job openJob2 = mock(Job.class);
        Job filledJob = mock(Job.class);
        Job closedJob = mock(Job.class);
        Job cancelledJob = mock(Job.class);

        when(openJob1.getStatus()).thenReturn(JobStatus.OPEN);
        when(openJob2.getStatus()).thenReturn(JobStatus.OPEN);
        when(filledJob.getStatus()).thenReturn(JobStatus.FILLED);
        when(closedJob.getStatus()).thenReturn(JobStatus.CLOSED);
        when(cancelledJob.getStatus()).thenReturn(JobStatus.CANCELLED);

        when(jobRepository.findAll())
                .thenReturn(List.of(
                        openJob1,
                        openJob2,
                        filledJob,
                        closedJob,
                        cancelledJob
                ));

        // Applications: one for each status.
        JobApplication pending = mock(JobApplication.class);
        JobApplication accepted = mock(JobApplication.class);
        JobApplication rejected = mock(JobApplication.class);
        JobApplication withdrawn = mock(JobApplication.class);

        when(pending.getStatus())
                .thenReturn(ApplicationStatus.PENDING);
        when(accepted.getStatus())
                .thenReturn(ApplicationStatus.ACCEPTED);
        when(rejected.getStatus())
                .thenReturn(ApplicationStatus.REJECTED);
        when(withdrawn.getStatus())
                .thenReturn(ApplicationStatus.WITHDRAWN);

        when(applicationRepository.findAll())
                .thenReturn(List.of(
                        pending,
                        accepted,
                        rejected,
                        withdrawn
                ));

        // Completions: two completed and one incomplete.
        EmploymentCompletion completed1 =
                mock(EmploymentCompletion.class);
        EmploymentCompletion completed2 =
                mock(EmploymentCompletion.class);
        EmploymentCompletion incomplete =
                mock(EmploymentCompletion.class);

        when(completed1.getStatus())
                .thenReturn(EmploymentCompletionStatus.COMPLETED);
        when(completed2.getStatus())
                .thenReturn(EmploymentCompletionStatus.COMPLETED);
        when(incomplete.getStatus())
                .thenReturn(EmploymentCompletionStatus.FARMER_CONFIRMED);

        when(completionRepository.findAll())
                .thenReturn(List.of(
                        completed1,
                        completed2,
                        incomplete
                ));

        // Payments: two paid and one pending.
        Payment paid1 = mock(Payment.class);
        Payment paid2 = mock(Payment.class);
        Payment pendingPayment = mock(Payment.class);

        when(paid1.getStatus()).thenReturn(PaymentStatus.PAID);
        when(paid2.getStatus()).thenReturn(PaymentStatus.PAID);
        when(pendingPayment.getStatus())
                .thenReturn(PaymentStatus.PENDING);

        when(paymentRepository.findAll())
                .thenReturn(List.of(
                        paid1,
                        paid2,
                        pendingPayment
                ));

        AnalyticsResponse response =
                reportingService.getPlatformAnalytics(ADMIN_EMAIL);

        // User statistics
        assertEquals(5, response.totalUsers());
        assertEquals(2, response.totalFarmers());
        assertEquals(2, response.totalWorkers());
        assertEquals(1, response.totalAdmins());
        assertEquals(3, response.activeUsers());
        assertEquals(2, response.inactiveUsers());

        // Job statistics
        assertEquals(5, response.totalJobs());
        assertEquals(2, response.openJobs());
        assertEquals(1, response.filledJobs());
        assertEquals(1, response.closedJobs());
        assertEquals(1, response.cancelledJobs());

        // Application statistics
        assertEquals(4, response.totalApplications());
        assertEquals(1, response.pendingApplications());
        assertEquals(1, response.acceptedApplications());
        assertEquals(1, response.rejectedApplications());
        assertEquals(1, response.withdrawnApplications());

        // Employment statistics
        assertEquals(3, response.totalCompletions());
        assertEquals(2, response.completedEmployments());

        // Payment statistics
        assertEquals(3, response.totalPayments());
        assertEquals(2, response.paidPayments());
        assertEquals(1, response.pendingPayments());

        verify(userRepository).findAll();
        verify(jobRepository).findAll();
        verify(applicationRepository).findAll();
        verify(completionRepository).findAll();
        verify(paymentRepository).findAll();
    }

    // ---------------------------------------------------------
    // EMPTY PLATFORM ANALYTICS
    // ---------------------------------------------------------

    @Test
    void getPlatformAnalyticsReturnsZeroForEmptyPlatform() {

        authenticateAdmin();
        mockEmptyPlatformData();

        AnalyticsResponse response =
                reportingService.getPlatformAnalytics(ADMIN_EMAIL);

        assertEquals(0, response.totalUsers());
        assertEquals(0, response.totalFarmers());
        assertEquals(0, response.totalWorkers());
        assertEquals(0, response.totalAdmins());
        assertEquals(0, response.activeUsers());
        assertEquals(0, response.inactiveUsers());

        assertEquals(0, response.totalJobs());
        assertEquals(0, response.openJobs());
        assertEquals(0, response.filledJobs());
        assertEquals(0, response.closedJobs());
        assertEquals(0, response.cancelledJobs());

        assertEquals(0, response.totalApplications());
        assertEquals(0, response.pendingApplications());
        assertEquals(0, response.acceptedApplications());
        assertEquals(0, response.rejectedApplications());
        assertEquals(0, response.withdrawnApplications());

        assertEquals(0, response.totalCompletions());
        assertEquals(0, response.completedEmployments());

        assertEquals(0, response.totalPayments());
        assertEquals(0, response.paidPayments());
        assertEquals(0, response.pendingPayments());
    }

    // ---------------------------------------------------------
    // USER AUTHENTICATION
    // ---------------------------------------------------------

    @Test
    void getPlatformAnalyticsRejectsUnknownUser() {

        when(userRepository.findByEmail(ADMIN_EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> reportingService.getPlatformAnalytics(ADMIN_EMAIL)
        );

        verify(userRepository, never()).findAll();
        verifyNoInteractions(
                jobRepository,
                applicationRepository,
                completionRepository,
                paymentRepository
        );
    }

    // ---------------------------------------------------------
    // ROLE AUTHORIZATION
    // ---------------------------------------------------------

    @Test
    void getPlatformAnalyticsRejectsFarmer() {

        User farmer = mock(User.class);

        when(userRepository.findByEmail(ADMIN_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles())
                .thenReturn(Set.of(Role.FARMER));

        assertThrows(
                AccessDeniedException.class,
                () -> reportingService.getPlatformAnalytics(ADMIN_EMAIL)
        );

        verify(userRepository, never()).findAll();
        verifyNoInteractions(
                jobRepository,
                applicationRepository,
                completionRepository,
                paymentRepository
        );
    }

    @Test
    void getPlatformAnalyticsRejectsWorker() {

        User worker = mock(User.class);

        when(userRepository.findByEmail(ADMIN_EMAIL))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles())
                .thenReturn(Set.of(Role.WORKER));

        assertThrows(
                AccessDeniedException.class,
                () -> reportingService.getPlatformAnalytics(ADMIN_EMAIL)
        );

        verify(userRepository, never()).findAll();
        verifyNoInteractions(
                jobRepository,
                applicationRepository,
                completionRepository,
                paymentRepository
        );
    }

    // ---------------------------------------------------------
    // EMAIL NORMALIZATION
    // ---------------------------------------------------------

    @Test
    void getPlatformAnalyticsTrimsAndLowercasesEmail() {

        String inputEmail = "  ADMIN@EXAMPLE.COM  ";

        User admin = mock(User.class);

        when(userRepository.findByEmail(ADMIN_EMAIL))
                .thenReturn(Optional.of(admin));

        when(admin.getRoles()).thenReturn(Set.of(Role.ADMIN));

        mockEmptyPlatformData();

        AnalyticsResponse response =
                reportingService.getPlatformAnalytics(inputEmail);

        assertNotNull(response);

        verify(userRepository).findByEmail(ADMIN_EMAIL);
    }

    // ---------------------------------------------------------
    // MIXED USER ROLES
    // ---------------------------------------------------------

    @Test
    void getPlatformAnalyticsCountsUsersWithMultipleRoles() {

        authenticateAdmin();

        User farmerWorker = mock(User.class);
        when(farmerWorker.getRoles())
                .thenReturn(Set.of(Role.FARMER, Role.WORKER));
        when(farmerWorker.isEnabled()).thenReturn(true);

        when(userRepository.findAll())
                .thenReturn(List.of(farmerWorker));

        when(jobRepository.findAll()).thenReturn(List.of());
        when(applicationRepository.findAll()).thenReturn(List.of());
        when(completionRepository.findAll()).thenReturn(List.of());
        when(paymentRepository.findAll()).thenReturn(List.of());

        AnalyticsResponse response =
                reportingService.getPlatformAnalytics(ADMIN_EMAIL);

        assertEquals(1, response.totalUsers());
        assertEquals(1, response.totalFarmers());
        assertEquals(1, response.totalWorkers());
        assertEquals(0, response.totalAdmins());
        assertEquals(1, response.activeUsers());
        assertEquals(0, response.inactiveUsers());
    }

    // ---------------------------------------------------------
    // ALL INACTIVE USERS
    // ---------------------------------------------------------

    @Test
    void getPlatformAnalyticsCountsAllUsersAsInactive() {

        authenticateAdmin();

        User farmer = mockUser(Role.FARMER, false);
        User worker = mockUser(Role.WORKER, false);

        when(userRepository.findAll())
                .thenReturn(List.of(farmer, worker));

        when(jobRepository.findAll()).thenReturn(List.of());
        when(applicationRepository.findAll()).thenReturn(List.of());
        when(completionRepository.findAll()).thenReturn(List.of());
        when(paymentRepository.findAll()).thenReturn(List.of());

        AnalyticsResponse response =
                reportingService.getPlatformAnalytics(ADMIN_EMAIL);

        assertEquals(2, response.totalUsers());
        assertEquals(0, response.activeUsers());
        assertEquals(2, response.inactiveUsers());
    }

    // ---------------------------------------------------------
    // MIXED COMPLETION AND PAYMENT STATUSES
    // ---------------------------------------------------------

    @Test
    void getPlatformAnalyticsCountsOnlyCompletedEmployments() {

        authenticateAdmin();

        EmploymentCompletion completed =
                mock(EmploymentCompletion.class);
        EmploymentCompletion farmerConfirmed =
                mock(EmploymentCompletion.class);
        EmploymentCompletion workerConfirmed =
                mock(EmploymentCompletion.class);

        when(completed.getStatus())
                .thenReturn(EmploymentCompletionStatus.COMPLETED);
        when(farmerConfirmed.getStatus())
                .thenReturn(EmploymentCompletionStatus.FARMER_CONFIRMED);
        when(workerConfirmed.getStatus())
                .thenReturn(EmploymentCompletionStatus.WORKER_CONFIRMED);

        when(userRepository.findAll()).thenReturn(List.of());
        when(jobRepository.findAll()).thenReturn(List.of());
        when(applicationRepository.findAll()).thenReturn(List.of());

        when(completionRepository.findAll())
                .thenReturn(List.of(
                        completed,
                        farmerConfirmed,
                        workerConfirmed
                ));

        Payment paid = mock(Payment.class);
        Payment pending = mock(Payment.class);

        when(paid.getStatus()).thenReturn(PaymentStatus.PAID);
        when(pending.getStatus()).thenReturn(PaymentStatus.PENDING);

        when(paymentRepository.findAll())
                .thenReturn(List.of(paid, pending));

        AnalyticsResponse response =
                reportingService.getPlatformAnalytics(ADMIN_EMAIL);

        assertEquals(3, response.totalCompletions());
        assertEquals(1, response.completedEmployments());

        assertEquals(2, response.totalPayments());
        assertEquals(1, response.paidPayments());
        assertEquals(1, response.pendingPayments());
    }

    // ---------------------------------------------------------
    // APPLICATION STATUS COUNTS
    // ---------------------------------------------------------

    @Test
    void getPlatformAnalyticsCountsEveryApplicationStatus() {

        authenticateAdmin();

        JobApplication pending1 = mock(JobApplication.class);
        JobApplication pending2 = mock(JobApplication.class);
        JobApplication accepted = mock(JobApplication.class);
        JobApplication rejected = mock(JobApplication.class);
        JobApplication withdrawn = mock(JobApplication.class);

        when(pending1.getStatus()).thenReturn(ApplicationStatus.PENDING);
        when(pending2.getStatus()).thenReturn(ApplicationStatus.PENDING);
        when(accepted.getStatus()).thenReturn(ApplicationStatus.ACCEPTED);
        when(rejected.getStatus()).thenReturn(ApplicationStatus.REJECTED);
        when(withdrawn.getStatus()).thenReturn(ApplicationStatus.WITHDRAWN);

        when(userRepository.findAll()).thenReturn(List.of());
        when(jobRepository.findAll()).thenReturn(List.of());

        when(applicationRepository.findAll())
                .thenReturn(List.of(
                        pending1,
                        pending2,
                        accepted,
                        rejected,
                        withdrawn
                ));

        when(completionRepository.findAll()).thenReturn(List.of());
        when(paymentRepository.findAll()).thenReturn(List.of());

        AnalyticsResponse response =
                reportingService.getPlatformAnalytics(ADMIN_EMAIL);

        assertEquals(5, response.totalApplications());
        assertEquals(2, response.pendingApplications());
        assertEquals(1, response.acceptedApplications());
        assertEquals(1, response.rejectedApplications());
        assertEquals(1, response.withdrawnApplications());
    }
}
