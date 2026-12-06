package com.krushisaheli.employment.attendance;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AttendanceResponse(

        Long attendanceId,

        Long jobId,

        String jobTitle,

        Long workerId,

        String workerName,

        AttendanceStatus status,

        LocalDate attendanceDate,

        String remarks,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}