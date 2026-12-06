
package com.krushisaheli.employment.completion;

import java.time.LocalDateTime;

public record EmploymentCompletionResponse(

        Long completionId,

        Long applicationId,

        Long jobId,

        String jobTitle,

        Long workerId,

        String workerName,

        Long farmerId,

        String farmerName,

        EmploymentCompletionStatus status,

        LocalDateTime farmerConfirmedAt,

        LocalDateTime workerConfirmedAt,

        LocalDateTime completedAt,

        LocalDateTime createdAt

) {
}
