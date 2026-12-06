
package com.krushisaheli.reporting.dto;

public record AnalyticsResponse(

        // User statistics
        long totalUsers,
        long totalFarmers,
        long totalWorkers,
        long totalAdmins,
        long activeUsers,
        long inactiveUsers,

        // Job statistics
        long totalJobs,
        long openJobs,
        long filledJobs,
        long closedJobs,
        long cancelledJobs,

        // Application statistics
        long totalApplications,
        long pendingApplications,
        long acceptedApplications,
        long rejectedApplications,
        long withdrawnApplications,

        // Employment statistics
        long totalCompletions,
        long completedEmployments,

        // Payment statistics
        long totalPayments,
        long paidPayments,
        long pendingPayments

) {
}
