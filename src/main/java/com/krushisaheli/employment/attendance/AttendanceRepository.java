package com.krushisaheli.employment.attendance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {

    // Check whether attendance already exists
    boolean existsByJob_IdAndWorker_IdAndAttendanceDate(
            Long jobId,
            Long workerId,
            LocalDate attendanceDate
    );

    // Find attendance for a particular worker and job
    Optional<Attendance> findByJob_IdAndWorker_IdAndAttendanceDate(
            Long jobId,
            Long workerId,
            LocalDate attendanceDate
    );

    // Get all attendance records for a worker
    List<Attendance> findByWorker_IdOrderByAttendanceDateDesc(
            Long workerId
    );

    // Get attendance records for a particular job
    List<Attendance> findByJob_IdOrderByAttendanceDateDesc(
            Long jobId
    );

    // Get attendance records for a worker on a particular job
    List<Attendance> findByJob_IdAndWorker_IdOrderByAttendanceDateDesc(
            Long jobId,
            Long workerId
    );
}