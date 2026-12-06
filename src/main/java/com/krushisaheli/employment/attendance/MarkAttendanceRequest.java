package com.krushisaheli.employment.attendance;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record MarkAttendanceRequest(

        @NotNull(message = "Worker ID is required")
        Long workerId,

        @NotNull(message = "Attendance date is required")
        LocalDate attendanceDate,

        @NotNull(message = "Attendance status is required")
        AttendanceStatus status,

        @Size(max = 500, message = "Remarks cannot exceed 500 characters")
        String remarks

) {
}