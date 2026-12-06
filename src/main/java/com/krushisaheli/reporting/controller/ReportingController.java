
package com.krushisaheli.reporting.controller;

import com.krushisaheli.reporting.dto.AnalyticsResponse;
import com.krushisaheli.reporting.service.ReportingService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    // Admin: Get complete platform analytics
    @GetMapping("/analytics")
    @PreAuthorize("hasRole('ADMIN')")
    public AnalyticsResponse getPlatformAnalytics(
            Authentication authentication
    ) {
        return reportingService.getPlatformAnalytics(
                authentication.getName()
        );
    }
}
