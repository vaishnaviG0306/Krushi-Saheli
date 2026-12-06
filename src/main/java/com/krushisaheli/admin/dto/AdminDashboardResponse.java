
package com.krushisaheli.admin.dto;

public record AdminDashboardResponse(

        long totalUsers,
        long totalFarmers,
        long totalWorkers,
        long activeUsers,
        long inactiveUsers,
        long totalJobs,
        long openJobs,
        long filledJobs,
        long closedJobs,
        long cancelledJobs,
        long totalApplications

) {
}

