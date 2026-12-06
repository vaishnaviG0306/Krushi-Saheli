
package com.krushisaheli.admin.dto;

import com.krushisaheli.marketplace.enums.JobStatus;
import jakarta.validation.constraints.NotNull;

public record AdminJobStatusRequest(

        @NotNull(message = "Job status is required")
        JobStatus status

) {
}
