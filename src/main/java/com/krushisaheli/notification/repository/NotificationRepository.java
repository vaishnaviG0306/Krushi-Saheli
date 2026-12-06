
package com.krushisaheli.notification.repository;

import com.krushisaheli.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    // Get all notifications for a user, newest first
    List<Notification> findByUser_IdOrderByCreatedAtDesc(
            Long userId
    );

    // Get unread notifications for a user
    List<Notification> findByUser_IdAndReadFalseOrderByCreatedAtDesc(
            Long userId
    );

    // Find a notification belonging to a specific user
    Optional<Notification> findByIdAndUser_Id(
            Long notificationId,
            Long userId
    );

    // Count unread notifications
    long countByUser_IdAndReadFalse(Long userId);
}
