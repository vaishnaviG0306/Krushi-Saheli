
package com.krushisaheli.notification.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.notification.dto.NotificationResponse;
import com.krushisaheli.notification.entity.Notification;
import com.krushisaheli.notification.entity.NotificationType;
import com.krushisaheli.notification.repository.NotificationRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    private static final Long USER_ID = 10L;
    private static final Long NOTIFICATION_ID = 20L;
    private static final String EMAIL = "user@example.com";

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationService notificationService;

    private User authenticateUser() {
        User user = mock(User.class);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(USER_ID);

        return user;
    }

    private Notification mockNotification(boolean read) {
        Notification notification = mock(Notification.class);

        when(notification.getId()).thenReturn(NOTIFICATION_ID);
        when(notification.getType())
                .thenReturn(NotificationType.APPLICATION_RECEIVED);
        when(notification.getTitle())
                .thenReturn("New application received");
        when(notification.getMessage())
                .thenReturn("A worker has applied for your job.");
        when(notification.isRead()).thenReturn(read);

        when(notification.getCreatedAt())
                .thenReturn(LocalDateTime.of(2026, 1, 1, 10, 0));

        when(notification.getReadAt())
                .thenReturn(read
                        ? LocalDateTime.of(2026, 1, 1, 11, 0)
                        : null);

        return notification;
    }

    private void assertNotificationResponse(
            NotificationResponse response,
            boolean expectedRead
    ) {
        assertNotNull(response);
        assertEquals(NOTIFICATION_ID, response.notificationId());
        assertEquals(
                NotificationType.APPLICATION_RECEIVED,
                response.type()
        );
        assertEquals(
                "New application received",
                response.title()
        );
        assertEquals(
                "A worker has applied for your job.",
                response.message()
        );
        assertEquals(expectedRead, response.read());
        assertNotNull(response.createdAt());

        if (expectedRead) {
            assertNotNull(response.readAt());
        } else {
            assertNull(response.readAt());
        }
    }

    // ---------------------------------------------------------
    // CREATE NOTIFICATION
    // ---------------------------------------------------------

    @Test
    void createNotificationSuccessfully() {

        User user = mock(User.class);

        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(user));

        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NotificationResponse response =
                notificationService.createNotification(
                        USER_ID,
                        NotificationType.APPLICATION_RECEIVED,
                        "New application received",
                        "A worker has applied for your job."
                );

        assertNotNull(response);
        assertEquals(
                NotificationType.APPLICATION_RECEIVED,
                response.type()
        );
        assertEquals("New application received", response.title());
        assertEquals(
                "A worker has applied for your job.",
                response.message()
        );
        assertFalse(response.read());

        ArgumentCaptor<Notification> captor =
                ArgumentCaptor.forClass(Notification.class);

        verify(notificationRepository).save(captor.capture());

        Notification saved = captor.getValue();

        assertSame(user, saved.getUser());
        assertEquals(
                NotificationType.APPLICATION_RECEIVED,
                saved.getType()
        );
        assertEquals("New application received", saved.getTitle());
        assertEquals(
                "A worker has applied for your job.",
                saved.getMessage()
        );
        assertFalse(saved.isRead());
    }

    @Test
    void createNotificationRejectsUnknownUser() {

        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.createNotification(
                        USER_ID,
                        NotificationType.GENERAL,
                        "Test",
                        "Test message"
                )
        );

        verifyNoInteractions(notificationRepository);
    }

    // ---------------------------------------------------------
    // GET MY NOTIFICATIONS
    // ---------------------------------------------------------

    @Test
    void getMyNotificationsSuccessfully() {

        authenticateUser();

        Notification notification = mockNotification(false);

        when(notificationRepository
                .findByUser_IdOrderByCreatedAtDesc(USER_ID))
                .thenReturn(List.of(notification));

        List<NotificationResponse> responses =
                notificationService.getMyNotifications(EMAIL);

        assertEquals(1, responses.size());
        assertNotificationResponse(responses.get(0), false);

        verify(notificationRepository)
                .findByUser_IdOrderByCreatedAtDesc(USER_ID);
    }

    @Test
    void getMyNotificationsReturnsEmptyList() {

        authenticateUser();

        when(notificationRepository
                .findByUser_IdOrderByCreatedAtDesc(USER_ID))
                .thenReturn(List.of());

        List<NotificationResponse> responses =
                notificationService.getMyNotifications(EMAIL);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void getMyNotificationsRejectsUnknownUser() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.getMyNotifications(EMAIL)
        );

        verifyNoInteractions(notificationRepository);
    }

    // ---------------------------------------------------------
    // GET UNREAD NOTIFICATIONS
    // ---------------------------------------------------------

    @Test
    void getUnreadNotificationsSuccessfully() {

        authenticateUser();

        Notification notification = mockNotification(false);

        when(notificationRepository
                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(USER_ID))
                .thenReturn(List.of(notification));

        List<NotificationResponse> responses =
                notificationService.getUnreadNotifications(EMAIL);

        assertEquals(1, responses.size());
        assertNotificationResponse(responses.get(0), false);

        verify(notificationRepository)
                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(USER_ID);
    }

    @Test
    void getUnreadNotificationsReturnsEmptyList() {

        authenticateUser();

        when(notificationRepository
                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(USER_ID))
                .thenReturn(List.of());

        List<NotificationResponse> responses =
                notificationService.getUnreadNotifications(EMAIL);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void getUnreadNotificationsRejectsUnknownUser() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.getUnreadNotifications(EMAIL)
        );

        verifyNoInteractions(notificationRepository);
    }

    // ---------------------------------------------------------
    // MARK AS READ
    // ---------------------------------------------------------

    @Test
    void markAsReadSuccessfully() {

        authenticateUser();

        Notification notification = mockNotification(false);

        when(notificationRepository
                .findByIdAndUser_Id(NOTIFICATION_ID, USER_ID))
                .thenReturn(Optional.of(notification));

        NotificationResponse response =
                notificationService.markAsRead(
                        NOTIFICATION_ID,
                        EMAIL
                );

        assertNotNull(response);
        assertEquals(NOTIFICATION_ID, response.notificationId());

        verify(notification).setRead(true);

        ArgumentCaptor<LocalDateTime> readAtCaptor =
                ArgumentCaptor.forClass(LocalDateTime.class);

        verify(notification).setReadAt(readAtCaptor.capture());

        assertNotNull(readAtCaptor.getValue());
    }

    @Test
    void markAsReadDoesNotUpdateAlreadyReadNotification() {

        authenticateUser();

        Notification notification = mockNotification(true);

        when(notificationRepository
                .findByIdAndUser_Id(NOTIFICATION_ID, USER_ID))
                .thenReturn(Optional.of(notification));

        NotificationResponse response =
                notificationService.markAsRead(
                        NOTIFICATION_ID,
                        EMAIL
                );

        assertNotNull(response);
        assertTrue(response.read());

        verify(notification, never()).setRead(true);
        verify(notification, never()).setReadAt(any(LocalDateTime.class));
    }

    @Test
    void markAsReadRejectsNotificationNotOwnedByUser() {

        authenticateUser();

        when(notificationRepository
                .findByIdAndUser_Id(NOTIFICATION_ID, USER_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.markAsRead(
                        NOTIFICATION_ID,
                        EMAIL
                )
        );

        verify(notificationRepository)
                .findByIdAndUser_Id(NOTIFICATION_ID, USER_ID);
    }

    @Test
    void markAsReadRejectsUnknownUser() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.markAsRead(
                        NOTIFICATION_ID,
                        EMAIL
                )
        );

        verifyNoInteractions(notificationRepository);
    }

    // ---------------------------------------------------------
    // GET UNREAD COUNT
    // ---------------------------------------------------------

    @Test
    void getUnreadCountSuccessfully() {

        authenticateUser();

        when(notificationRepository
                .countByUser_IdAndReadFalse(USER_ID))
                .thenReturn(5L);

        long count = notificationService.getUnreadCount(EMAIL);

        assertEquals(5L, count);

        verify(notificationRepository)
                .countByUser_IdAndReadFalse(USER_ID);
    }

    @Test
    void getUnreadCountReturnsZero() {

        authenticateUser();

        when(notificationRepository
                .countByUser_IdAndReadFalse(USER_ID))
                .thenReturn(0L);

        long count = notificationService.getUnreadCount(EMAIL);

        assertEquals(0L, count);
    }

    @Test
    void getUnreadCountRejectsUnknownUser() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.getUnreadCount(EMAIL)
        );

        verifyNoInteractions(notificationRepository);
    }

    // ---------------------------------------------------------
    // USER ISOLATION
    // ---------------------------------------------------------

    @Test
    void markAsReadUsesAuthenticatedUsersId() {

        User user = authenticateUser();

        Notification notification = mockNotification(false);

        when(notificationRepository
                .findByIdAndUser_Id(NOTIFICATION_ID, USER_ID))
                .thenReturn(Optional.of(notification));

        notificationService.markAsRead(NOTIFICATION_ID, EMAIL);

        verify(user).getId();

        verify(notificationRepository)
                .findByIdAndUser_Id(NOTIFICATION_ID, USER_ID);
    }
}
