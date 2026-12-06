
package com.krushisaheli.notification.dto;

import com.krushisaheli.notification.entity.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotificationRequest(

        @NotNull(message = "Recipient user ID is required")
        Long userId,

        @NotNull(message = "Notification type is required")
        NotificationType type,

        @NotBlank(message = "Notification title is required")
        @Size(max = 200, message = "Title cannot exceed 200 characters")
        String title,

        @NotBlank(message = "Notification message is required")
        @Size(max = 1000, message = "Message cannot exceed 1000 characters")
        String message

) {
}
