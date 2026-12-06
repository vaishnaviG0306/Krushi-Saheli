
package com.krushisaheli.employment.attendance;

import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.repository.JobRepository;
import com.krushisaheli.marketplace.enums.ApplicationStatus;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final JobApplicationRepository applicationRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            JobRepository jobRepository,
            UserRepository userRepository,
            JobApplicationRepository applicationRepository
    ) {
        this.attendanceRepository = attendanceRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
    }

    // Farmer marks attendance for an accepted worker
    @Transactional
    public AttendanceResponse markAttendance(
            Long jobId,
            String email,
            MarkAttendanceRequest request
    ) {

        User farmer = getUserByEmail(email);
        validateRole(farmer, Role.FARMER);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found")
                );

        if (!job.getFarmer().getId().equals(farmer.getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to mark attendance for this job"
            );
        }

        User worker = userRepository.findById(request.workerId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Worker not found")
                );

        validateRole(worker, Role.WORKER);

        boolean accepted = applicationRepository
                .findByJob_IdAndWorker_IdAndStatus(
                        jobId,
                        worker.getId(),
                        ApplicationStatus.ACCEPTED
                )
                .isPresent();

        if (!accepted) {
            throw new IllegalArgumentException(
                    "Attendance can only be marked for an accepted worker"
            );
        }

        LocalDate attendanceDate = request.attendanceDate();

        if (attendanceDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Attendance date cannot be in the future"
            );
        }

        if (attendanceDate.isBefore(job.getStartDate())
                || attendanceDate.isAfter(job.getEndDate())) {
            throw new IllegalArgumentException(
                    "Attendance date must be within the job dates"
            );
        }

        boolean alreadyMarked = attendanceRepository
                .existsByJob_IdAndWorker_IdAndAttendanceDate(
                        jobId,
                        worker.getId(),
                        attendanceDate
                );

        if (alreadyMarked) {
            throw new IllegalArgumentException(
                    "Attendance has already been marked for this date"
            );
        }

        Attendance attendance = new Attendance();

        attendance.setJob(job);
        attendance.setWorker(worker);
        attendance.setStatus(request.status());
        attendance.setAttendanceDate(attendanceDate);
        attendance.setRemarks(request.remarks());

        Attendance savedAttendance =
                attendanceRepository.save(attendance);

        return mapToResponse(savedAttendance);
    }

    // Worker views their own attendance history
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getMyAttendance(String email) {

        User worker = getUserByEmail(email);
        validateRole(worker, Role.WORKER);

        return attendanceRepository
                .findByWorker_IdOrderByAttendanceDateDesc(worker.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Farmer views attendance for their own job
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getJobAttendance(
            Long jobId,
            String email
    ) {

        User farmer = getUserByEmail(email);
        validateRole(farmer, Role.FARMER);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found")
                );

        if (!job.getFarmer().getId().equals(farmer.getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to view this job's attendance"
            );
        }

        return attendanceRepository
                .findByJob_IdOrderByAttendanceDateDesc(jobId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );
    }

    private void validateRole(User user, Role requiredRole) {

        if (!user.getRoles().contains(requiredRole)) {
            throw new IllegalArgumentException(
                    "You are not authorized to perform this operation"
            );
        }
    }

    private AttendanceResponse mapToResponse(Attendance attendance) {

        return new AttendanceResponse(
                attendance.getId(),
                attendance.getJob().getId(),
                attendance.getJob().getTitle(),
                attendance.getWorker().getId(),
                attendance.getWorker().getFullName(),
                attendance.getStatus(),
                attendance.getAttendanceDate(),
                attendance.getRemarks(),
                attendance.getCreatedAt(),
                attendance.getUpdatedAt()
        );
    }
}
