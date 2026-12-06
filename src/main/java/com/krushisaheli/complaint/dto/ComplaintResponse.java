
package com.krushisaheli.complaint.dto;

import com.krushisaheli.complaint.enums.ComplaintCategory;
import com.krushisaheli.complaint.enums.ComplaintStatus;

import java.time.LocalDateTime;

public record ComplaintResponse(

        Long complaintId,

        Long complainantId,

        String complainantName,

        Long againstUserId,

        String againstUserName,

        ComplaintCategory category,

        String subject,

        String description,

        ComplaintStatus status,

        String adminRemarks,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}
