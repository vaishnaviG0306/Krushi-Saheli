
package com.krushisaheli.admin.service;

import com.krushisaheli.admin.dto.AdminUserResponse;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AdminActivityLogService activityLogService;

    @InjectMocks
    private AdminUserService adminUserService;

    private User user;

    @BeforeEach
    void setUp() {
        user = mock(User.class);
    }

    private void stubUserDetails() {
        when(user.getId()).thenReturn(1L);
        when(user.getFullName()).thenReturn("Test User");
        when(user.getEmail()).thenReturn("test@example.com");
        when(user.getPhoneNumber()).thenReturn("9876543210");
        when(user.isEnabled()).thenReturn(true);
        when(user.getRoles()).thenReturn(Set.of(Role.FARMER));
        when(user.getCreatedAt()).thenReturn(null);
        when(user.getUpdatedAt()).thenReturn(null);
    }

    @Test
    void getAllUsersShouldReturnMappedUsers() {
        stubUserDetails();
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<AdminUserResponse> result = adminUserService.getAllUsers();

        assertEquals(1, result.size());
        assertNotNull(result.get(0));
        verify(userRepository).findAll();
    }

    @Test
    void getAllUsersShouldReturnEmptyListWhenNoUsersExist() {
        when(userRepository.findAll()).thenReturn(List.of());

        List<AdminUserResponse> result = adminUserService.getAllUsers();

        assertTrue(result.isEmpty());
        verify(userRepository).findAll();
    }

    @Test
    void getUsersByRoleShouldReturnMatchingUsers() {
        stubUserDetails();
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<AdminUserResponse> result =
                adminUserService.getUsersByRole(Role.FARMER);

        assertEquals(1, result.size());
        assertNotNull(result.get(0));
        verify(userRepository).findAll();
    }

    @Test
    void getUsersByRoleShouldReturnEmptyListWhenNoUsersMatch() {
        when(user.getRoles()).thenReturn(Set.of(Role.WORKER));
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<AdminUserResponse> result =
                adminUserService.getUsersByRole(Role.FARMER);

        assertTrue(result.isEmpty());
        verify(userRepository).findAll();
    }

    @Test
    void getUsersByRoleShouldReturnEmptyListWhenNoUsersExist() {
        when(userRepository.findAll()).thenReturn(List.of());

        List<AdminUserResponse> result =
                adminUserService.getUsersByRole(Role.WORKER);

        assertTrue(result.isEmpty());
    }

    @Test
    void getUserByIdShouldReturnMappedUser() {
        stubUserDetails();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        AdminUserResponse result = adminUserService.getUserById(1L);

        assertNotNull(result);
        verify(userRepository).findById(1L);
    }

    @Test
    void getUserByIdShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminUserService.getUserById(99L)
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findById(99L);
    }

    @Test
    void updateUserStatusShouldActivateDisabledUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(user.getRoles()).thenReturn(Set.of(Role.FARMER));
        when(user.isEnabled()).thenReturn(false, true);
        when(user.getId()).thenReturn(1L);
        when(user.getFullName()).thenReturn("Test User");
        when(userRepository.save(user)).thenReturn(user);

        AdminUserResponse result =
                adminUserService.updateUserStatus(1L, true);

        assertNotNull(result);
        verify(user).setEnabled(true);
        verify(userRepository).save(user);
        verify(activityLogService).logActivity(
                "USER_ACTIVATED",
                "USER",
                1L,
                "Activated account of Test User"
        );
    }

    @Test
    void updateUserStatusShouldDeactivateEnabledUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(user.getRoles()).thenReturn(Set.of(Role.WORKER));
        when(user.isEnabled()).thenReturn(true, false);
        when(user.getId()).thenReturn(1L);
        when(user.getFullName()).thenReturn("Test User");
        when(userRepository.save(user)).thenReturn(user);

        AdminUserResponse result =
                adminUserService.updateUserStatus(1L, false);

        assertNotNull(result);
        verify(user).setEnabled(false);
        verify(userRepository).save(user);
        verify(activityLogService).logActivity(
                "USER_DEACTIVATED",
                "USER",
                1L,
                "Deactivated account of Test User"
        );
    }

    @Test
    void updateUserStatusShouldNotSaveWhenStatusIsUnchanged() {
        stubUserDetails();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        AdminUserResponse result =
                adminUserService.updateUserStatus(1L, true);

        assertNotNull(result);
        verify(userRepository, never()).save(any(User.class));
        verify(user, never()).setEnabled(anyBoolean());
        verifyNoInteractions(activityLogService);
    }

    @Test
    void updateUserStatusShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminUserService.updateUserStatus(99L, true)
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(activityLogService);
    }

    @Test
    void updateUserStatusShouldRejectAdminAccount() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(user.getRoles()).thenReturn(Set.of(Role.ADMIN));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminUserService.updateUserStatus(1L, false)
        );

        assertEquals(
                "Admin accounts cannot be modified through this operation",
                exception.getMessage()
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(activityLogService);
    }

    @Test
    void updateUserStatusShouldNotSaveOrLogWhenAdminStatusIsUnchanged() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(user.getRoles()).thenReturn(Set.of(Role.ADMIN));

        assertThrows(
                IllegalArgumentException.class,
                () -> adminUserService.updateUserStatus(1L, true)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(activityLogService);
    }
}
