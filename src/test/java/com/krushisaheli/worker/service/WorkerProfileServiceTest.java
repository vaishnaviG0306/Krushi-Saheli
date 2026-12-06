
package com.krushisaheli.worker.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.worker.dto.WorkerProfileRequest;
import com.krushisaheli.worker.dto.WorkerProfileResponse;
import com.krushisaheli.worker.entity.WorkerProfile;
import com.krushisaheli.worker.repository.WorkerProfileRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkerProfileServiceTest {

    @Mock
    private WorkerProfileRepository workerProfileRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private WorkerProfileService workerProfileService;

    // 1. Successfully retrieve worker profile
    @Test
    void getProfileShouldReturnWorkerProfile() {

        createWorkerUser();

        WorkerProfile profile = mock(WorkerProfile.class);
        LocalDateTime createdAt = LocalDateTime.now();

        when(workerProfileRepository.findByUser_Id(1L))
                .thenReturn(Optional.of(profile));

        when(profile.getId()).thenReturn(10L);
        when(profile.getAddress()).thenReturn("Akkalkot Road");
        when(profile.getVillage()).thenReturn("Akkalkot");
        when(profile.getDistrict()).thenReturn("Solapur");
        when(profile.getState()).thenReturn("Maharashtra");
        when(profile.getPinCode()).thenReturn("413216");
        when(profile.getExperience()).thenReturn("3 years");
        when(profile.isAvailable()).thenReturn(true);
        when(profile.getCreatedAt()).thenReturn(createdAt);

        WorkerProfileResponse response =
                workerProfileService.getProfile("worker@test.com");

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Akkalkot Road", response.getAddress());
        assertEquals("Akkalkot", response.getVillage());
        assertEquals("Solapur", response.getDistrict());
        assertEquals("Maharashtra", response.getState());
        assertEquals("413216", response.getPinCode());
        assertEquals("3 years", response.getExperience());
        assertTrue(response.isAvailable());
        assertEquals(createdAt, response.getCreatedAt());

        verify(userRepository).findByEmail("worker@test.com");
        verify(workerProfileRepository).findByUser_Id(1L);
    }

    // 2. Successfully update worker profile
    @Test
    void updateProfileShouldUpdateAllFields() {

        createWorkerUser();

        WorkerProfile profile = mock(WorkerProfile.class);

        when(workerProfileRepository.findByUser_Id(1L))
                .thenReturn(Optional.of(profile));

        WorkerProfileRequest request = new WorkerProfileRequest();

        request.setAddress("New Farm Road");
        request.setVillage("Akkalkot");
        request.setDistrict("Solapur");
        request.setState("Maharashtra");
        request.setPinCode("413216");
        request.setExperience("5 years of harvesting experience");

        assertDoesNotThrow(() ->
                workerProfileService.updateProfile(
                        "worker@test.com", request
                )
        );

        verify(profile).setAddress("New Farm Road");
        verify(profile).setVillage("Akkalkot");
        verify(profile).setDistrict("Solapur");
        verify(profile).setState("Maharashtra");
        verify(profile).setPinCode("413216");
        verify(profile).setExperience(
                "5 years of harvesting experience"
        );
    }

    // 3. Reject update when user does not exist
    @Test
    void updateProfileShouldRejectUnknownUser() {

        when(userRepository.findByEmail("unknown@test.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> workerProfileService.updateProfile(
                        "unknown@test.com",
                        new WorkerProfileRequest()
                )
        );

        assertEquals("User not found", exception.getMessage());

        verifyNoInteractions(workerProfileRepository);
    }

    // 4. Reject retrieval when user does not exist
    @Test
    void getProfileShouldRejectUnknownUser() {

        when(userRepository.findByEmail("unknown@test.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> workerProfileService.getProfile("unknown@test.com")
        );

        assertEquals("User not found", exception.getMessage());

        verifyNoInteractions(workerProfileRepository);
    }

    // 5. Reject profile update for non-worker
    @Test
    void updateProfileShouldRejectNonWorker() {

        User user = mock(User.class);

        when(userRepository.findByEmail("farmer@test.com"))
                .thenReturn(Optional.of(user));

        when(user.getRoles()).thenReturn(Set.of(Role.FARMER));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> workerProfileService.updateProfile(
                        "farmer@test.com",
                        new WorkerProfileRequest()
                )
        );

        assertEquals(
                "Only workers can update worker profiles",
                exception.getMessage()
        );

        verifyNoInteractions(workerProfileRepository);
    }

    // 6. Reject profile retrieval for non-worker
    @Test
    void getProfileShouldRejectNonWorker() {

        User user = mock(User.class);

        when(userRepository.findByEmail("farmer@test.com"))
                .thenReturn(Optional.of(user));

        when(user.getRoles()).thenReturn(Set.of(Role.FARMER));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> workerProfileService.getProfile("farmer@test.com")
        );

        assertEquals(
                "Only workers can access worker profiles",
                exception.getMessage()
        );

        verifyNoInteractions(workerProfileRepository);
    }

    // 7. Reject update when worker profile does not exist
    @Test
    void updateProfileShouldRejectMissingWorkerProfile() {

        createWorkerUser();

        when(workerProfileRepository.findByUser_Id(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> workerProfileService.updateProfile(
                        "worker@test.com",
                        new WorkerProfileRequest()
                )
        );

        assertEquals(
                "Worker profile not found",
                exception.getMessage()
        );
    }

    // 8. Reject retrieval when worker profile does not exist
    @Test
    void getProfileShouldRejectMissingWorkerProfile() {

        createWorkerUser();

        when(workerProfileRepository.findByUser_Id(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> workerProfileService.getProfile("worker@test.com")
        );

        assertEquals(
                "Worker profile not found",
                exception.getMessage()
        );
    }

    // Helper method to prepare a valid worker user
    private User createWorkerUser() {

        User user = mock(User.class);

        when(userRepository.findByEmail("worker@test.com"))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(1L);
        when(user.getRoles()).thenReturn(Set.of(Role.WORKER));

        return user;
    }
}
