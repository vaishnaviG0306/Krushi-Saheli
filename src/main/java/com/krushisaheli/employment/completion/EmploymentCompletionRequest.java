package com.krushisaheli.employment.completion;

import jakarta.validation.constraints.NotNull;

public record EmploymentCompletionRequest(

        @NotNull(message = "Application ID is required")
        Long applicationId

) {
}