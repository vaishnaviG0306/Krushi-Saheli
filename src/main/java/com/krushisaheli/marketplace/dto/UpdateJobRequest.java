
package com.krushisaheli.marketplace.dto;

import com.krushisaheli.marketplace.enums.JobCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateJobRequest(

        @NotBlank
        @Size(max = 150)
        String title,

        @NotBlank
        @Size(max = 2000)
        String description,

        @NotNull
        JobCategory category,

        @NotNull
        @DecimalMin("1.00")
        BigDecimal wagePerDay,

        @NotNull
        @FutureOrPresent
        LocalDate startDate,

        @NotNull
        @FutureOrPresent
        LocalDate endDate,

        @NotNull
        @Min(1)
        @Max(1000)
        Integer requiredWorkers,

        @NotBlank
        @Size(max = 100)
        String village,

        @NotBlank
        @Size(max = 100)
        String district,

        @NotBlank
        @Size(max = 100)
        String state,

        @NotBlank
        @Pattern(regexp = "^[0-9]{6}$")
        String pinCode
) {
}
