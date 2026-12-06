
package com.krushisaheli.admin.controller;

import com.krushisaheli.admin.dto.AdminActivityLogResponse;
import com.krushisaheli.admin.service.AdminActivityLogService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/activity-logs")
@PreAuthorize("hasRole('ADMIN')")
public class AdminActivityLogController {

    private final AdminActivityLogService activityLogService;

    public AdminActivityLogController(
            AdminActivityLogService activityLogService) {

        this.activityLogService = activityLogService;
    }

    // Get all Admin activity logs
    @GetMapping
    public ResponseEntity<List<AdminActivityLogResponse>>
    getAllActivities() {

        return ResponseEntity.ok(
                activityLogService.getAllActivities()
        );
    }
}
