
package com.krushisaheli.notification.dto;

import com.krushisaheli.notification.entity.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(

        Long notificationId,

        NotificationType type,

        String title,

        String message,

        boolean read,

        LocalDateTime readAt,

        LocalDateTime createdAt

) {
}
