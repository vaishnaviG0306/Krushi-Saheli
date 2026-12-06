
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

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private static final BigDecimal HALF_DAY_MULTIPLIER =
            new BigDecimal("0.50");

    private final PaymentRepository paymentRepository;
    private final JobApplicationRepository applicationRepository;
    private final AttendanceRepository attendanceRepository;
    private final EmploymentCompletionRepository completionRepository;
    private final UserRepository userRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            JobApplicationRepository applicationRepository,
            AttendanceRepository attendanceRepository,
            EmploymentCompletionRepository completionRepository,
            UserRepository userRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.applicationRepository = applicationRepository;
        this.attendanceRepository = attendanceRepository;
        this.completionRepository = completionRepository;
        this.userRepository = userRepository;
    }

    // Farmer creates a payment record after employment completion
    @Transactional
    public PaymentResponse createPayment(
            CreatePaymentRequest request,
            String email
    ) {
        User farmer = getUser(email);

        if (!farmer.getRoles().contains(Role.FARMER)) {
            throw new IllegalArgumentException(
                    "Only farmers can create payment records"
            );
        }

        JobApplication application =
                applicationRepository.findByIdAndJob_Farmer_Id(
                        request.applicationId(),
                        farmer.getId()
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Application not found or access denied"
                        )
                );

        if (application.getStatus()
                != com.krushisaheli.marketplace.enums.ApplicationStatus.ACCEPTED) {
            throw new IllegalArgumentException(
                    "Payment can only be created for accepted applications"
            );
        }

        EmploymentCompletion completion =
                completionRepository.findByApplication_Id(
                        application.getId()
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Employment completion record not found"
                        )
                );

        if (completion.getStatus()
                != EmploymentCompletionStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Both farmer and worker must confirm employment completion"
            );
        }

        if (paymentRepository.existsByApplication_Id(application.getId())) {
            throw new IllegalArgumentException(
                    "Payment record already exists for this application"
            );
        }

        List<Attendance> attendanceRecords =
                attendanceRepository
                        .findByJob_IdAndWorker_IdOrderByAttendanceDateDesc(
                                application.getJob().getId(),
                                application.getWorker().getId()
                        );

        if (attendanceRecords.isEmpty()) {
            throw new IllegalArgumentException(
                    "Attendance records are required to calculate payment"
            );
        }

        BigDecimal amount = calculatePayment(
                attendanceRecords,
                application
        );

        Payment payment = new Payment();
        payment.setApplication(application);
        payment.setAmount(amount);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setPaymentMethod(request.paymentMethod());
        payment.setTransactionReference(
                request.transactionReference()
        );
        payment.setNotes(request.notes());

        Payment savedPayment = paymentRepository.save(payment);

        return mapToResponse(savedPayment);
    }

    // Calculate total wages using attendance
    private BigDecimal calculatePayment(
            List<Attendance> attendanceRecords,
            JobApplication application
    ) {
        BigDecimal dailyWage = new BigDecimal(
                String.valueOf(application.getJob().getWagePerDay())
        );

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Attendance attendance : attendanceRecords) {

            if (attendance.getStatus() == AttendanceStatus.PRESENT) {
                totalAmount = totalAmount.add(dailyWage);

            } else if (attendance.getStatus()
                    == AttendanceStatus.HALF_DAY) {
                totalAmount = totalAmount.add(
                        dailyWage.multiply(HALF_DAY_MULTIPLIER)
                );
            }
            // ABSENT contributes zero wages.
        }

        return totalAmount.setScale(2, RoundingMode.HALF_UP);
    }

    // Farmer marks a pending payment as paid
    @Transactional
    public PaymentResponse markPaymentPaid(
            Long paymentId,
            String email
    ) {
        User farmer = getUser(email);

        if (!farmer.getRoles().contains(Role.FARMER)) {
            throw new IllegalArgumentException(
                    "Only farmers can mark payments as paid"
            );
        }

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Payment record not found"
                        )
                );

        if (!payment.getApplication().getJob()
                .getFarmer().getId().equals(farmer.getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to update this payment"
            );
        }

        if (payment.getStatus() == PaymentStatus.PAID) {
            throw new IllegalArgumentException(
                    "Payment has already been marked as paid"
            );
        }

        payment.setStatus(PaymentStatus.PAID);
        payment.setPaymentDate(LocalDateTime.now());

        Payment updatedPayment = paymentRepository.save(payment);

        return mapToResponse(updatedPayment);
    }

    // Worker views their payment history
    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments(String email) {

        User worker = getUser(email);

        if (!worker.getRoles().contains(Role.WORKER)) {
            throw new IllegalArgumentException(
                    "Only workers can view worker payment history"
            );
        }

        return paymentRepository
                .findByApplication_Worker_IdOrderByCreatedAtDesc(
                        worker.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Farmer views payments for their jobs
    @Transactional(readOnly = true)
    public List<PaymentResponse> getFarmerPayments(String email) {

        User farmer = getUser(email);

        if (!farmer.getRoles().contains(Role.FARMER)) {
            throw new IllegalArgumentException(
                    "Only farmers can view farmer payment records"
            );
        }

        return paymentRepository
                .findByApplication_Job_Farmer_IdOrderByCreatedAtDesc(
                        farmer.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );
    }

    private PaymentResponse mapToResponse(Payment payment) {

        JobApplication application = payment.getApplication();

        return new PaymentResponse(
                payment.getId(),
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getJob().getFarmer().getId(),
                application.getJob().getFarmer().getFullName(),
                application.getWorker().getId(),
                application.getWorker().getFullName(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getPaymentMethod(),
                payment.getPaymentDate(),
                payment.getTransactionReference(),
                payment.getNotes(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}
