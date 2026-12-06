
package com.krushisaheli.admin.dto;

import java.time.LocalDateTime;

public record AdminActivityLogResponse(
        Long id,
        Long adminUserId,
        String adminName,
        String adminEmail,
        String action,
        String targetType,
        Long targetId,
        String description,
        LocalDateTime createdAt
) {
}
