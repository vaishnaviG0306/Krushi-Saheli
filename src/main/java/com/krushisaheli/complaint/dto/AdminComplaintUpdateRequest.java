
package com.krushisaheli.complaint.dto;

import com.krushisaheli.complaint.enums.ComplaintStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdminComplaintUpdateRequest(

        @NotNull(message = "Complaint status is required")
        ComplaintStatus status,

        @Size(max = 2000, message = "Admin remarks cannot exceed 2000 characters")
        String adminRemarks

) {
}
