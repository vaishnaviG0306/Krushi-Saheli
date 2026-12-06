
package com.krushisaheli.notification.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.notification.dto.NotificationResponse;
import com.krushisaheli.notification.entity.Notification;
import com.krushisaheli.notification.entity.NotificationType;
import com.krushisaheli.notification.repository.NotificationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // Create notification internally for a user
    @Transactional
    public NotificationResponse createNotification(
            Long userId,
            NotificationType type,
            String title,
            String message) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRead(false);

        Notification saved = notificationRepository.save(notification);

        return mapToResponse(saved);
    }

    // Get all notifications of the logged-in user
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(String email) {

        User user = getUserByEmail(email);

        return notificationRepository
                .findByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get unread notifications
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(String email) {

        User user = getUserByEmail(email);

        return notificationRepository
                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Mark a notification as read
    @Transactional
    public NotificationResponse markAsRead(Long notificationId, String email) {

        User user = getUserByEmail(email);

        Notification notification = notificationRepository
                .findByIdAndUser_Id(notificationId, user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Notification not found"));

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
        }

        return mapToResponse(notification);
    }

    // Get unread notification count
    @Transactional(readOnly = true)
    public long getUnreadCount(String email) {

        User user = getUserByEmail(email);

        return notificationRepository
                .countByUser_IdAndReadFalse(user.getId());
    }

    // Find user by email
    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));
    }

    // Convert entity into response DTO
    private NotificationResponse mapToResponse(Notification notification) {

        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.isRead(),
                notification.getReadAt(),
                notification.getCreatedAt()
        );
    }
}
