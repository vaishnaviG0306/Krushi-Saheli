
package com.krushisaheli.admin.dto;

import com.krushisaheli.marketplace.enums.ApplicationStatus;

import java.time.LocalDateTime;

public record AdminApplicationResponse(

        Long applicationId,

        Long jobId,
        String jobTitle,

        Long farmerId,
        String farmerName,

        Long workerId,
        String workerName,

        ApplicationStatus status,

        String coverMessage,

        LocalDateTime appliedAt,
        LocalDateTime updatedAt

) {
}
