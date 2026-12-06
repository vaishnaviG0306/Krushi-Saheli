
package com.krushisaheli.employment.attendance;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // Farmer marks attendance for an accepted worker
    @PostMapping("/jobs/{jobId}")
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceResponse markAttendance(
            @PathVariable Long jobId,
            @Valid @RequestBody MarkAttendanceRequest request,
            Authentication authentication
    ) {

        return attendanceService.markAttendance(
                jobId,
                authentication.getName(),
                request
        );
    }

    // Worker views their own attendance history
    @GetMapping("/my-attendance")
    public List<AttendanceResponse> getMyAttendance(
            Authentication authentication
    ) {

        return attendanceService.getMyAttendance(
                authentication.getName()
        );
    }

    // Farmer views attendance for their job
    @GetMapping("/jobs/{jobId}")
    public List<AttendanceResponse> getJobAttendance(
            @PathVariable Long jobId,
            Authentication authentication
    ) {

        return attendanceService.getJobAttendance(
                jobId,
                authentication.getName()
        );
    }
}
