
package com.krushisaheli.complaint.dto;

import com.krushisaheli.complaint.enums.ComplaintCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateComplaintRequest(

        Long againstUserId,

        @NotNull(message = "Complaint category is required")
        ComplaintCategory category,

        @NotBlank(message = "Complaint subject is required")
        @Size(max = 200, message = "Subject cannot exceed 200 characters")
        String subject,

        @NotBlank(message = "Complaint description is required")
        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description

) {
}
