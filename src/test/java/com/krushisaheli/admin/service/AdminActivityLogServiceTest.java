
package com.krushisaheli.admin.service;

import com.krushisaheli.admin.dto.AdminActivityLogResponse;
import com.krushisaheli.admin.entity.AdminActivityLog;
import com.krushisaheli.admin.repository.AdminActivityLogRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminActivityLogServiceTest {

    @Mock
    private AdminActivityLogRepository activityLogRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminActivityLogService adminActivityLogService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticate(String email) {
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        email,
                        "password",
                        List.of()
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    @Test
    void logActivityShouldSaveActivityForAdmin() {
        authenticate("admin@krushisaheli.com");

        User admin = mock(User.class);

        when(admin.getRoles()).thenReturn(Set.of(Role.ADMIN));

        when(userRepository.findByEmail("admin@krushisaheli.com"))
                .thenReturn(Optional.of(admin));

        adminActivityLogService.logActivity(
                "USER_UPDATED",
                "USER",
                10L,
                "Updated user profile"
        );

        ArgumentCaptor<AdminActivityLog> captor =
                ArgumentCaptor.forClass(AdminActivityLog.class);

        verify(activityLogRepository).save(captor.capture());

        AdminActivityLog savedLog = captor.getValue();

        assertSame(admin, savedLog.getAdmin());
        assertEquals("USER_UPDATED", savedLog.getAction());
        assertEquals("USER", savedLog.getTargetType());
        assertEquals(10L, savedLog.getTargetId());
        assertEquals("Updated user profile", savedLog.getDescription());

        verify(userRepository).findByEmail("admin@krushisaheli.com");
    }

    @Test
    void logActivityShouldRejectMissingAuthentication() {
        SecurityContextHolder.clearContext();

        assertThrows(
                IllegalStateException.class,
                () -> adminActivityLogService.logActivity(
                        "USER_UPDATED",
                        "USER",
                        10L,
                        "Updated user profile"
                )
        );

        verifyNoInteractions(userRepository, activityLogRepository);
    }

    @Test
    void logActivityShouldRejectUnauthenticatedUser() {
        Authentication authentication =
                mock(Authentication.class);

        when(authentication.isAuthenticated()).thenReturn(false);

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        assertThrows(
                IllegalStateException.class,
                () -> adminActivityLogService.logActivity(
                        "USER_UPDATED",
                        "USER",
                        10L,
                        "Updated user profile"
                )
        );

        verifyNoInteractions(userRepository, activityLogRepository);
    }

    @Test
    void logActivityShouldRejectAuthenticationWithNullUsername() {
        Authentication authentication =
                mock(Authentication.class);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn(null);

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        assertThrows(
                IllegalStateException.class,
                () -> adminActivityLogService.logActivity(
                        "USER_UPDATED",
                        "USER",
                        10L,
                        "Updated user profile"
                )
        );

        verifyNoInteractions(userRepository, activityLogRepository);
    }

    @Test
    void logActivityShouldRejectUnknownAdminAccount() {
        authenticate("unknown@krushisaheli.com");

        when(userRepository.findByEmail("unknown@krushisaheli.com"))
                .thenReturn(Optional.empty());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> adminActivityLogService.logActivity(
                        "USER_UPDATED",
                        "USER",
                        10L,
                        "Updated user profile"
                )
        );

        assertEquals("Admin account not found", exception.getMessage());

        verify(activityLogRepository, never()).save(any());
    }

    @Test
    void logActivityShouldRejectNonAdminUser() {
        authenticate("farmer@krushisaheli.com");

        User farmer = mock(User.class);

        when(userRepository.findByEmail("farmer@krushisaheli.com"))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles()).thenReturn(Set.of(Role.FARMER));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> adminActivityLogService.logActivity(
                        "USER_UPDATED",
                        "USER",
                        10L,
                        "Updated user profile"
                )
        );

        assertEquals(
                "Only Admin users can create Admin activity logs",
                exception.getMessage()
        );

        verify(activityLogRepository, never()).save(any());
    }

    @Test
    void getAllActivitiesShouldReturnMappedActivityLogs() {
        User admin = mock(User.class);

        when(admin.getId()).thenReturn(1L);
        when(admin.getFullName()).thenReturn("System Admin");
        when(admin.getEmail()).thenReturn("admin@krushisaheli.com");

        LocalDateTime createdAt = LocalDateTime.of(
                2026, 12, 6, 10, 30
        );

        AdminActivityLog firstLog = mock(AdminActivityLog.class);
        AdminActivityLog secondLog = mock(AdminActivityLog.class);

        when(firstLog.getId()).thenReturn(101L);
        when(firstLog.getAdmin()).thenReturn(admin);
        when(firstLog.getAction()).thenReturn("USER_UPDATED");
        when(firstLog.getTargetType()).thenReturn("USER");
        when(firstLog.getTargetId()).thenReturn(10L);
        when(firstLog.getDescription())
                .thenReturn("Updated user profile");
        when(firstLog.getCreatedAt()).thenReturn(createdAt);

        when(secondLog.getId()).thenReturn(102L);
        when(secondLog.getAdmin()).thenReturn(admin);
        when(secondLog.getAction()).thenReturn("JOB_DELETED");
        when(secondLog.getTargetType()).thenReturn("JOB");
        when(secondLog.getTargetId()).thenReturn(20L);
        when(secondLog.getDescription())
                .thenReturn("Deleted inappropriate job");
        when(secondLog.getCreatedAt()).thenReturn(createdAt.minusDays(1));

        when(activityLogRepository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(firstLog, secondLog));

        List<AdminActivityLogResponse> responses =
                adminActivityLogService.getAllActivities();

        assertEquals(2, responses.size());

        AdminActivityLogResponse firstResponse = responses.get(0);

        assertEquals(101L, firstResponse.id());
        assertEquals(1L, firstResponse.adminUserId());
        assertEquals("System Admin", firstResponse.adminName());
        assertEquals("admin@krushisaheli.com", firstResponse.adminEmail());
        assertEquals("USER_UPDATED", firstResponse.action());
        assertEquals("USER", firstResponse.targetType());
        assertEquals(10L, firstResponse.targetId());
        assertEquals("Updated user profile", firstResponse.description());
        assertEquals(createdAt, firstResponse.createdAt());

        AdminActivityLogResponse secondResponse = responses.get(1);

        assertEquals(102L, secondResponse.id());
        assertEquals("JOB_DELETED", secondResponse.action());
        assertEquals("JOB", secondResponse.targetType());
        assertEquals(20L, secondResponse.targetId());
        assertEquals(
                "Deleted inappropriate job",
                secondResponse.description()
        );

        verify(activityLogRepository)
                .findAllByOrderByCreatedAtDesc();
    }

    @Test
    void getAllActivitiesShouldReturnEmptyListWhenNoLogsExist() {
        when(activityLogRepository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of());

        List<AdminActivityLogResponse> responses =
                adminActivityLogService.getAllActivities();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(activityLogRepository)
                .findAllByOrderByCreatedAtDesc();
    }
}
