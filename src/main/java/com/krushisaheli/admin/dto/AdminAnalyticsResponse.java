
package com.krushisaheli.admin.dto;

import java.math.BigDecimal;

public record AdminAnalyticsResponse(

        // User analytics
        long totalUsers,
        long totalFarmers,
        long totalWorkers,
        long activeUsers,
        long inactiveUsers,

        // Job analytics
        long totalJobs,
        long openJobs,
        long filledJobs,
        long closedJobs,
        long cancelledJobs,

        // Application analytics
        long totalApplications,
        long pendingApplications,
        long acceptedApplications,
        long rejectedApplications,
        long withdrawnApplications,

        // Employment analytics
        long totalEmployments,
        long inProgressEmployments,
        long farmerConfirmedEmployments,
        long workerConfirmedEmployments,
        long completedEmployments,

        // Payment analytics
        long totalPayments,
        long paidPayments,
        long pendingPayments,
        BigDecimal totalPaymentAmount,
        BigDecimal paidPaymentAmount,
        BigDecimal pendingPaymentAmount

) {
}
