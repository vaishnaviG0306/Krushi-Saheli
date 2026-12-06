
package com.krushisaheli.marketplace.dto;

import com.krushisaheli.marketplace.enums.JobCategory;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class JobRequest {

    @NotBlank(message = "Job title is required")
    @Size(max = 150, message = "Job title cannot exceed 150 characters")
    private String title;

    @NotBlank(message = "Job description is required")
    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    @NotNull(message = "Job category is required")
    private JobCategory category;

    @NotNull(message = "Daily wage is required")
    @DecimalMin(value = "1.00", message = "Daily wage must be at least 1")
    private BigDecimal wagePerDay;

    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date cannot be in the past")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @FutureOrPresent(message = "End date cannot be in the past")
    private LocalDate endDate;

    @NotNull(message = "Required workers count is required")
    @Min(value = 1, message = "At least one worker is required")
    @Max(value = 1000, message = "Maximum 1000 workers can be requested")
    private Integer requiredWorkers;

    @NotBlank(message = "Village is required")
    @Size(max = 100)
    private String village;

    @NotBlank(message = "District is required")
    @Size(max = 100)
    private String district;

    @NotBlank(message = "State is required")
    @Size(max = 100)
    private String state;

    @NotBlank(message = "PIN code is required")
    @Pattern(
            regexp = "^[0-9]{6}$",
            message = "PIN code must contain exactly 6 digits"
    )
    private String pinCode;
}
