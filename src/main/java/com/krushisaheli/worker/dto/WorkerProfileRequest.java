
package com.krushisaheli.worker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkerProfileRequest {

    @NotBlank(message = "Address is required")
    @Size(max = 500, message = "Address cannot exceed 500 characters")
    private String address;

    @NotBlank(message = "Village is required")
    @Size(max = 100, message = "Village cannot exceed 100 characters")
    private String village;

    @NotBlank(message = "District is required")
    @Size(max = 100, message = "District cannot exceed 100 characters")
    private String district;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State cannot exceed 100 characters")
    private String state;

    @NotBlank(message = "PIN code is required")
    @Pattern(
            regexp = "^[0-9]{6}$",
            message = "PIN code must contain exactly 6 digits"
    )
    private String pinCode;

    @Size(max = 500, message = "Experience cannot exceed 500 characters")
    private String experience;
}
