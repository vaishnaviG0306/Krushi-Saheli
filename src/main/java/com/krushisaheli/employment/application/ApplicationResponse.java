
package com.krushisaheli.employment.application;

import com.krushisaheli.marketplace.enums.ApplicationStatus;

import java.time.LocalDateTime;

public record ApplicationResponse(

        Long applicationId,

        Long jobId,
        String jobTitle,

        Long workerId,
        String workerName,

        ApplicationStatus status,

        String coverMessage,

        LocalDateTime appliedAt,
        LocalDateTime updatedAt

) {
}
