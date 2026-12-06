
package com.krushisaheli.employment.payment;

import com.krushisaheli.employment.application.JobApplication;
import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.employment.attendance.Attendance;
import com.krushisaheli.employment.attendance.AttendanceRepository;
import com.krushisaheli.employment.attendance.AttendanceStatus;
import com.krushisaheli.employment.completion.EmploymentCompletion;
import com.krushisaheli.employment.completion.EmploymentCompletionRepository;
import com.krushisaheli.employment.completion.EmploymentCompletionStatus;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.ApplicationStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    private static final String FARMER_EMAIL = "farmer@test.com";
    private static final String WORKER_EMAIL = "worker@test.com";

    private static final Long FARMER_ID = 10L;
    private static final Long WORKER_ID = 20L;
    private static final Long APPLICATION_ID = 30L;
    private static final Long JOB_ID = 40L;
    private static final Long PAYMENT_ID = 50L;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private JobApplicationRepository applicationRepository;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private EmploymentCompletionRepository completionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PaymentService paymentService;

    private CreatePaymentRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new CreatePaymentRequest(
                APPLICATION_ID,
                PaymentMethod.UPI,
                "TXN-12345",
                "Harvesting wages"
        );
    }

    // ---------------------------------------------------------
    // AUTHENTICATION HELPERS
    // ---------------------------------------------------------

    private User authenticateFarmer() {
        User farmer = mock(User.class);

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles())
                .thenReturn(Set.of(Role.FARMER));

        return farmer;
    }

    private User authenticateFarmerWithId() {
        User farmer = authenticateFarmer();

        when(farmer.getId()).thenReturn(FARMER_ID);

        return farmer;
    }

    private User authenticateWorker() {
        User worker = mock(User.class);

        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles())
                .thenReturn(Set.of(Role.WORKER));

        when(worker.getId()).thenReturn(WORKER_ID);

        return worker;
    }

    // ---------------------------------------------------------
    // APPLICATION GRAPH HELPERS
    // ---------------------------------------------------------

    private JobApplication stubApplicationForCalculation() {
        JobApplication application = mock(JobApplication.class);
        Job job = mock(Job.class);
        User worker = mock(User.class);

        when(application.getId()).thenReturn(APPLICATION_ID);
        when(application.getJob()).thenReturn(job);
        when(application.getWorker()).thenReturn(worker);

        when(job.getId()).thenReturn(JOB_ID);
        when(worker.getId()).thenReturn(WORKER_ID);

        return application;
    }

    private JobApplication stubApplicationForResponse() {
        JobApplication application = mock(JobApplication.class);
        Job job = mock(Job.class);
        User farmer = mock(User.class);
        User worker = mock(User.class);

        when(application.getId()).thenReturn(APPLICATION_ID);
        when(application.getJob()).thenReturn(job);
        when(application.getWorker()).thenReturn(worker);

        when(job.getId()).thenReturn(JOB_ID);
        when(job.getTitle()).thenReturn("Wheat Harvesting");
        when(job.getFarmer()).thenReturn(farmer);

        when(farmer.getId()).thenReturn(FARMER_ID);
        when(farmer.getFullName()).thenReturn("Test Farmer");

        when(worker.getId()).thenReturn(WORKER_ID);
        when(worker.getFullName()).thenReturn("Test Worker");

        return application;
    }

    private JobApplication stubApplicationForOwnership() {
        JobApplication application = mock(JobApplication.class);
        Job job = mock(Job.class);
        User farmer = mock(User.class);

        when(application.getJob()).thenReturn(job);
        when(job.getFarmer()).thenReturn(farmer);
        when(farmer.getId()).thenReturn(FARMER_ID);

        return application;
    }

    private void stubAcceptedCompletedApplication(
            JobApplication application
    ) {
        when(application.getStatus())
                .thenReturn(ApplicationStatus.ACCEPTED);

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID,
                FARMER_ID
        )).thenReturn(Optional.of(application));

        EmploymentCompletion completion =
                mock(EmploymentCompletion.class);

        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.of(completion));

        when(completion.getStatus())
                .thenReturn(EmploymentCompletionStatus.COMPLETED);

        when(paymentRepository.existsByApplication_Id(APPLICATION_ID))
                .thenReturn(false);
    }

    private Attendance attendance(AttendanceStatus status) {
        Attendance attendance = mock(Attendance.class);

        when(attendance.getStatus()).thenReturn(status);

        return attendance;
    }

    private Payment createExistingPayment(
            JobApplication application,
            PaymentStatus status
    ) {
        Payment payment = new Payment();

        payment.setApplication(application);
        payment.setAmount(new BigDecimal("250.00"));
        payment.setStatus(status);
        payment.setPaymentMethod(PaymentMethod.UPI);
        payment.setTransactionReference("TXN-12345");
        payment.setNotes("Harvesting wages");

        return payment;
    }

    // ---------------------------------------------------------
    // CREATE PAYMENT TESTS
    // ---------------------------------------------------------

    @Test
    void createPaymentSuccessfullyCalculatesWages() {
        authenticateFarmerWithId();

        JobApplication application = stubApplicationForResponse();

        stubAcceptedCompletedApplication(application);

        when(application.getJob().getWagePerDay())
                .thenReturn(new BigDecimal("100.00"));

        List<Attendance> records = List.of(
                attendance(AttendanceStatus.PRESENT),
                attendance(AttendanceStatus.PRESENT),
                attendance(AttendanceStatus.HALF_DAY),
                attendance(AttendanceStatus.ABSENT)
        );

        when(attendanceRepository
                .findByJob_IdAndWorker_IdOrderByAttendanceDateDesc(
                        JOB_ID,
                        WORKER_ID
                )).thenReturn(records);

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response =
                paymentService.createPayment(
                        validRequest,
                        FARMER_EMAIL
                );

        assertNotNull(response);
        assertEquals(APPLICATION_ID, response.applicationId());
        assertEquals(JOB_ID, response.jobId());
        assertEquals("Wheat Harvesting", response.jobTitle());
        assertEquals(FARMER_ID, response.farmerId());
        assertEquals("Test Farmer", response.farmerName());
        assertEquals(WORKER_ID, response.workerId());
        assertEquals("Test Worker", response.workerName());

        assertEquals(new BigDecimal("250.00"), response.amount());

        assertEquals(PaymentStatus.PENDING, response.status());
        assertEquals(PaymentMethod.UPI, response.paymentMethod());
        assertEquals("TXN-12345", response.transactionReference());
        assertEquals("Harvesting wages", response.notes());

        ArgumentCaptor<Payment> captor =
                ArgumentCaptor.forClass(Payment.class);

        verify(paymentRepository).save(captor.capture());

        Payment savedPayment = captor.getValue();

        assertSame(application, savedPayment.getApplication());
        assertEquals(new BigDecimal("250.00"), savedPayment.getAmount());
        assertEquals(PaymentStatus.PENDING, savedPayment.getStatus());
        assertEquals(PaymentMethod.UPI, savedPayment.getPaymentMethod());
    }

    @Test
    void createPaymentRejectsUnknownUser() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals("User not found", exception.getMessage());

        verifyNoInteractions(applicationRepository);
        verifyNoInteractions(paymentRepository);
    }

    @Test
    void createPaymentRejectsNonFarmer() {
        User user = mock(User.class);

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(user));

        when(user.getRoles()).thenReturn(Set.of(Role.WORKER));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Only farmers can create payment records",
                exception.getMessage()
        );

        verifyNoInteractions(applicationRepository);
        verifyNoInteractions(paymentRepository);
    }

    @Test
    void createPaymentRejectsApplicationNotFound() {
        authenticateFarmerWithId();

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID,
                FARMER_ID
        )).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Application not found or access denied",
                exception.getMessage()
        );

        verifyNoInteractions(completionRepository);
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void createPaymentRejectsNonAcceptedApplication() {
        authenticateFarmerWithId();

        JobApplication application = mock(JobApplication.class);

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID,
                FARMER_ID
        )).thenReturn(Optional.of(application));

        when(application.getStatus())
                .thenReturn(ApplicationStatus.PENDING);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Payment can only be created for accepted applications",
                exception.getMessage()
        );

        verifyNoInteractions(completionRepository);
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void createPaymentRejectsMissingCompletionRecord() {
        authenticateFarmerWithId();

        JobApplication application = mock(JobApplication.class);

        when(application.getId()).thenReturn(APPLICATION_ID);
        when(application.getStatus())
                .thenReturn(ApplicationStatus.ACCEPTED);

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID,
                FARMER_ID
        )).thenReturn(Optional.of(application));

        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Employment completion record not found",
                exception.getMessage()
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void createPaymentRejectsIncompleteEmployment() {
        authenticateFarmerWithId();

        JobApplication application = mock(JobApplication.class);

        when(application.getId()).thenReturn(APPLICATION_ID);
        when(application.getStatus())
                .thenReturn(ApplicationStatus.ACCEPTED);

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID,
                FARMER_ID
        )).thenReturn(Optional.of(application));

        EmploymentCompletion completion =
                mock(EmploymentCompletion.class);

        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.of(completion));

        when(completion.getStatus())
                .thenReturn(EmploymentCompletionStatus.FARMER_CONFIRMED);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Both farmer and worker must confirm employment completion",
                exception.getMessage()
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void createPaymentRejectsDuplicatePayment() {
        authenticateFarmerWithId();

        JobApplication application = mock(JobApplication.class);

        when(application.getId()).thenReturn(APPLICATION_ID);
        when(application.getStatus())
                .thenReturn(ApplicationStatus.ACCEPTED);

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID,
                FARMER_ID
        )).thenReturn(Optional.of(application));

        EmploymentCompletion completion =
                mock(EmploymentCompletion.class);

        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.of(completion));

        when(completion.getStatus())
                .thenReturn(EmploymentCompletionStatus.COMPLETED);

        when(paymentRepository.existsByApplication_Id(APPLICATION_ID))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Payment record already exists for this application",
                exception.getMessage()
        );

        verifyNoInteractions(attendanceRepository);
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void createPaymentRejectsMissingAttendance() {
        authenticateFarmerWithId();

        JobApplication application = stubApplicationForCalculation();

        stubAcceptedCompletedApplication(application);

        when(attendanceRepository
                .findByJob_IdAndWorker_IdOrderByAttendanceDateDesc(
                        JOB_ID,
                        WORKER_ID
                )).thenReturn(List.of());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Attendance records are required to calculate payment",
                exception.getMessage()
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void createPaymentCalculatesHalfDayWageCorrectly() {
        authenticateFarmerWithId();

        JobApplication application = stubApplicationForResponse();

        stubAcceptedCompletedApplication(application);

        when(application.getJob().getWagePerDay())
                .thenReturn(new BigDecimal("150.00"));

        List<Attendance> records = List.of(
                attendance(AttendanceStatus.HALF_DAY),
                attendance(AttendanceStatus.HALF_DAY)
        );

        when(attendanceRepository
                .findByJob_IdAndWorker_IdOrderByAttendanceDateDesc(
                        JOB_ID,
                        WORKER_ID
                )).thenReturn(records);

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response =
                paymentService.createPayment(
                        validRequest,
                        FARMER_EMAIL
                );

        assertEquals(new BigDecimal("150.00"), response.amount());
    }

    @Test
    void createPaymentRoundsCalculatedAmountToTwoDecimalPlaces() {
        authenticateFarmerWithId();

        JobApplication application = stubApplicationForResponse();

        stubAcceptedCompletedApplication(application);

        when(application.getJob().getWagePerDay())
                .thenReturn(new BigDecimal("100.01"));

        List<Attendance> records = List.of(
                attendance(AttendanceStatus.HALF_DAY)
        );

        when(attendanceRepository
                .findByJob_IdAndWorker_IdOrderByAttendanceDateDesc(
                        JOB_ID,
                        WORKER_ID
                )).thenReturn(records);

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response =
                paymentService.createPayment(
                        validRequest,
                        FARMER_EMAIL
                );

        assertEquals(new BigDecimal("50.01"), response.amount());
    }

    // ---------------------------------------------------------
    // MARK PAYMENT AS PAID TESTS
    // ---------------------------------------------------------

    @Test
    void markPaymentPaidSuccessfully() {
        authenticateFarmerWithId();

        JobApplication application = stubApplicationForResponse();

        Payment payment = createExistingPayment(
                application,
                PaymentStatus.PENDING
        );

        when(paymentRepository.findById(PAYMENT_ID))
                .thenReturn(Optional.of(payment));

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response =
                paymentService.markPaymentPaid(
                        PAYMENT_ID,
                        FARMER_EMAIL
                );

        assertEquals(PaymentStatus.PAID, response.status());
        assertNotNull(response.paymentDate());
        assertEquals(new BigDecimal("250.00"), response.amount());

        verify(paymentRepository).save(payment);
    }

    @Test
    void markPaymentPaidRejectsUnknownUser() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.markPaymentPaid(
                        PAYMENT_ID,
                        FARMER_EMAIL
                )
        );

        assertEquals("User not found", exception.getMessage());

        verify(paymentRepository, never()).findById(any());
    }

    @Test
    void markPaymentPaidRejectsNonFarmer() {
        User user = mock(User.class);

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(user));

        when(user.getRoles()).thenReturn(Set.of(Role.WORKER));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.markPaymentPaid(
                        PAYMENT_ID,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Only farmers can mark payments as paid",
                exception.getMessage()
        );

        verify(paymentRepository, never()).findById(any());
    }

    @Test
    void markPaymentPaidRejectsMissingPayment() {
        authenticateFarmer();

        when(paymentRepository.findById(PAYMENT_ID))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.markPaymentPaid(
                        PAYMENT_ID,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Payment record not found",
                exception.getMessage()
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void markPaymentPaidRejectsAnotherFarmersPayment() {
        authenticateFarmerWithId();

        // Build only the graph needed for this ownership rejection.
        // Do not stub the original farmer and then replace it.
        JobApplication application = mock(JobApplication.class);
        Job job = mock(Job.class);
        User differentFarmer = mock(User.class);

        when(application.getJob()).thenReturn(job);
        when(job.getFarmer()).thenReturn(differentFarmer);
        when(differentFarmer.getId()).thenReturn(999L);

        Payment payment = createExistingPayment(
                application,
                PaymentStatus.PENDING
        );

        when(paymentRepository.findById(PAYMENT_ID))
                .thenReturn(Optional.of(payment));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.markPaymentPaid(
                        PAYMENT_ID,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "You are not authorized to update this payment",
                exception.getMessage()
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void markPaymentPaidRejectsAlreadyPaidPayment() {
        authenticateFarmerWithId();

        JobApplication application = stubApplicationForOwnership();

        Payment payment = createExistingPayment(
                application,
                PaymentStatus.PAID
        );

        when(paymentRepository.findById(PAYMENT_ID))
                .thenReturn(Optional.of(payment));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.markPaymentPaid(
                        PAYMENT_ID,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Payment has already been marked as paid",
                exception.getMessage()
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    // ---------------------------------------------------------
    // WORKER PAYMENT HISTORY TESTS
    // ---------------------------------------------------------

    @Test
    void getMyPaymentsSuccessfully() {
        authenticateWorker();

        JobApplication application = stubApplicationForResponse();

        Payment payment = createExistingPayment(
                application,
                PaymentStatus.PAID
        );

        when(paymentRepository
                .findByApplication_Worker_IdOrderByCreatedAtDesc(WORKER_ID))
                .thenReturn(List.of(payment));

        List<PaymentResponse> responses =
                paymentService.getMyPayments(WORKER_EMAIL);

        assertEquals(1, responses.size());

        PaymentResponse response = responses.get(0);

        assertEquals(APPLICATION_ID, response.applicationId());
        assertEquals(JOB_ID, response.jobId());
        assertEquals(WORKER_ID, response.workerId());
        assertEquals(FARMER_ID, response.farmerId());
        assertEquals(PaymentStatus.PAID, response.status());
        assertEquals(new BigDecimal("250.00"), response.amount());
    }

    @Test
    void getMyPaymentsReturnsEmptyListWhenNoPaymentsExist() {
        authenticateWorker();

        when(paymentRepository
                .findByApplication_Worker_IdOrderByCreatedAtDesc(WORKER_ID))
                .thenReturn(List.of());

        List<PaymentResponse> responses =
                paymentService.getMyPayments(WORKER_EMAIL);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void getMyPaymentsRejectsNonWorker() {
        User user = mock(User.class);

        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(user));

        when(user.getRoles()).thenReturn(Set.of(Role.FARMER));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.getMyPayments(WORKER_EMAIL)
        );

        assertEquals(
                "Only workers can view worker payment history",
                exception.getMessage()
        );

        verify(paymentRepository, never())
                .findByApplication_Worker_IdOrderByCreatedAtDesc(any());
    }

    // ---------------------------------------------------------
    // FARMER PAYMENT HISTORY TESTS
    // ---------------------------------------------------------

    @Test
    void getFarmerPaymentsSuccessfully() {
        authenticateFarmerWithId();

        JobApplication application = stubApplicationForResponse();

        Payment payment = createExistingPayment(
                application,
                PaymentStatus.PENDING
        );

        when(paymentRepository
                .findByApplication_Job_Farmer_IdOrderByCreatedAtDesc(
                        FARMER_ID
                )).thenReturn(List.of(payment));

        List<PaymentResponse> responses =
                paymentService.getFarmerPayments(FARMER_EMAIL);

        assertEquals(1, responses.size());

        PaymentResponse response = responses.get(0);

        assertEquals(APPLICATION_ID, response.applicationId());
        assertEquals(JOB_ID, response.jobId());
        assertEquals(FARMER_ID, response.farmerId());
        assertEquals(WORKER_ID, response.workerId());
        assertEquals(PaymentStatus.PENDING, response.status());
    }

    @Test
    void getFarmerPaymentsReturnsEmptyListWhenNoPaymentsExist() {
        authenticateFarmerWithId();

        when(paymentRepository
                .findByApplication_Job_Farmer_IdOrderByCreatedAtDesc(
                        FARMER_ID
                )).thenReturn(List.of());

        List<PaymentResponse> responses =
                paymentService.getFarmerPayments(FARMER_EMAIL);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void getFarmerPaymentsRejectsNonFarmer() {
        User user = mock(User.class);

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(user));

        when(user.getRoles()).thenReturn(Set.of(Role.WORKER));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.getFarmerPayments(FARMER_EMAIL)
        );

        assertEquals(
                "Only farmers can view farmer payment records",
                exception.getMessage()
        );

        verify(paymentRepository, never())
                .findByApplication_Job_Farmer_IdOrderByCreatedAtDesc(any());
    }
}
