
package com.krushisaheli.identity.service;

import com.krushisaheli.common.exception.ResourceAlreadyExistsException;
import com.krushisaheli.common.security.JwtService;
import com.krushisaheli.farmer.entity.FarmerProfile;
import com.krushisaheli.farmer.repository.FarmerProfileRepository;
import com.krushisaheli.identity.dto.LoginRequest;
import com.krushisaheli.identity.dto.LoginResponse;
import com.krushisaheli.identity.dto.RegisterRequest;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.worker.entity.WorkerProfile;
import com.krushisaheli.worker.repository.WorkerProfileRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private FarmerProfileRepository farmerProfileRepository;

    @Mock
    private WorkerProfileRepository workerProfileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    // REGISTRATION TESTS

    @Test
    void registerFarmerSuccessfully() {

        RegisterRequest request = createRegisterRequest(
                "  Test Farmer  ",
                "  FARMER@EXAMPLE.COM  ",
                "password123",
                Role.FARMER
        );

        User savedUser = mock(User.class);

        when(userRepository.existsByEmail("farmer@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        when(savedUser.getId()).thenReturn(101L);

        Long userId = authService.register(request);

        assertEquals(101L, userId);

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        User capturedUser = userCaptor.getValue();

        assertEquals("Test Farmer", capturedUser.getFullName());
        assertEquals("farmer@example.com", capturedUser.getEmail());
        assertEquals("encodedPassword", capturedUser.getPassword());
        assertEquals(Set.of(Role.FARMER), capturedUser.getRoles());

        verify(passwordEncoder).encode("password123");
        verify(farmerProfileRepository).save(any(FarmerProfile.class));
        verify(workerProfileRepository, never()).save(any(WorkerProfile.class));
    }

    @Test
    void registerWorkerSuccessfully() {

        RegisterRequest request = createRegisterRequest(
                "Test Worker",
                "worker@example.com",
                "password123",
                Role.WORKER
        );

        User savedUser = mock(User.class);

        when(userRepository.existsByEmail("worker@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        when(savedUser.getId()).thenReturn(102L);

        Long userId = authService.register(request);

        assertEquals(102L, userId);

        verify(workerProfileRepository).save(any(WorkerProfile.class));
        verify(farmerProfileRepository, never()).save(any(FarmerProfile.class));
    }

    @Test
    void registerShouldRejectDuplicateEmail() {

        RegisterRequest request = createRegisterRequest(
                "Test Farmer",
                "farmer@example.com",
                "password123",
                Role.FARMER
        );

        when(userRepository.existsByEmail("farmer@example.com"))
                .thenReturn(true);

        assertThrows(
                ResourceAlreadyExistsException.class,
                () -> authService.register(request)
        );

        verify(userRepository, never()).save(any(User.class));

        verifyNoInteractions(
                farmerProfileRepository,
                workerProfileRepository,
                passwordEncoder
        );
    }

    @Test
    void registerShouldRejectAdminRole() {

        RegisterRequest request = createRegisterRequest(
                "Test Admin",
                "admin@example.com",
                "password123",
                Role.ADMIN
        );

        when(userRepository.existsByEmail("admin@example.com"))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        verify(userRepository, never()).save(any(User.class));

        verifyNoInteractions(
                farmerProfileRepository,
                workerProfileRepository,
                passwordEncoder
        );
    }

    // LOGIN TESTS

    @Test
    void loginSuccessfully() {

        LoginRequest request = createLoginRequest(
                "  FARMER@EXAMPLE.COM  ",
                "password123"
        );

        User user = createMockUser(
                101L,
                "Test Farmer",
                "farmer@example.com",
                "encodedPassword",
                true,
                Set.of(Role.FARMER)
        );

        when(userRepository.findByEmail("farmer@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123",
                "encodedPassword"
        )).thenReturn(true);

        when(jwtService.generateAccessToken(user))
                .thenReturn("test-jwt-token");

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("test-jwt-token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(101L, response.getUserId());
        assertEquals("Test Farmer", response.getFullName());
        assertEquals("farmer@example.com", response.getEmail());
        assertEquals(Set.of(Role.FARMER), response.getRoles());

        verify(userRepository).findByEmail("farmer@example.com");
        verify(passwordEncoder).matches(
                "password123",
                "encodedPassword"
        );
        verify(jwtService).generateAccessToken(user);
    }

    @Test
    void loginShouldRejectUnknownEmail() {

        LoginRequest request = createLoginRequest(
                "unknown@example.com",
                "password123"
        );

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request)
        );

        verify(passwordEncoder, never()).matches(any(), any());
        verifyNoInteractions(jwtService);
    }

    @Test
    void loginShouldRejectIncorrectPassword() {

        LoginRequest request = createLoginRequest(
                "farmer@example.com",
                "wrongpassword"
        );

        User user = mock(User.class);

        when(user.getPassword()).thenReturn("encodedPassword");

        when(userRepository.findByEmail("farmer@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrongpassword",
                "encodedPassword"
        )).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request)
        );

        verify(jwtService, never()).generateAccessToken(any(User.class));
    }

    @Test
    void loginShouldRejectDisabledAccount() {

        LoginRequest request = createLoginRequest(
                "farmer@example.com",
                "password123"
        );

        User user = mock(User.class);

        when(user.getPassword()).thenReturn("encodedPassword");
        when(user.isEnabled()).thenReturn(false);

        when(userRepository.findByEmail("farmer@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123",
                "encodedPassword"
        )).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request)
        );

        assertEquals("Account is disabled", exception.getMessage());

        verify(jwtService, never()).generateAccessToken(any(User.class));
    }

    // HELPER METHODS

    private RegisterRequest createRegisterRequest(
            String fullName,
            String email,
            String password,
            Role role
    ) {

        RegisterRequest request = new RegisterRequest();

        request.setFullName(fullName);
        request.setEmail(email);
        request.setPassword(password);
        request.setPhoneNumber("9876543210");
        request.setRole(role);

        return request;
    }

    private LoginRequest createLoginRequest(
            String email,
            String password
    ) {

        LoginRequest request = new LoginRequest();

        request.setEmail(email);
        request.setPassword(password);

        return request;
    }

    private User createMockUser(
            Long id,
            String fullName,
            String email,
            String password,
            boolean enabled,
            Set<Role> roles
    ) {

        User user = mock(User.class);

        when(user.getId()).thenReturn(id);
        when(user.getFullName()).thenReturn(fullName);
        when(user.getEmail()).thenReturn(email);
        when(user.getPassword()).thenReturn(password);
        when(user.isEnabled()).thenReturn(enabled);
        when(user.getRoles()).thenReturn(roles);

        return user;
    }
}
