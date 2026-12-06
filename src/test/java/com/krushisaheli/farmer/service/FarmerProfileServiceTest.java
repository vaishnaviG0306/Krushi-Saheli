
package com.krushisaheli.farmer.service;

import com.krushisaheli.farmer.dto.FarmerProfileRequest;
import com.krushisaheli.farmer.dto.FarmerProfileResponse;
import com.krushisaheli.farmer.entity.FarmerProfile;
import com.krushisaheli.farmer.repository.FarmerProfileRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;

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
class FarmerProfileServiceTest {

    @Mock
    private FarmerProfileRepository farmerProfileRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FarmerProfileService farmerProfileService;

    // 1. Successfully retrieve farmer profile
    @Test
    void getProfileShouldReturnFarmerProfile() {

        User user = createFarmerUser();
        FarmerProfile profile = mock(FarmerProfile.class);

        LocalDateTime createdAt = LocalDateTime.now();

        when(farmerProfileRepository.findByUser_Id(1L))
                .thenReturn(Optional.of(profile));

        when(profile.getId()).thenReturn(10L);
        when(profile.getFarmName()).thenReturn("Green Valley Farm");
        when(profile.getFarmAddress()).thenReturn("Akkalkot Road");
        when(profile.getVillage()).thenReturn("Akkalkot");
        when(profile.getDistrict()).thenReturn("Solapur");
        when(profile.getState()).thenReturn("Maharashtra");
        when(profile.getPinCode()).thenReturn("413216");
        when(profile.getCreatedAt()).thenReturn(createdAt);

        FarmerProfileResponse response =
                farmerProfileService.getProfile("farmer@test.com");

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Green Valley Farm", response.getFarmName());
        assertEquals("Akkalkot Road", response.getFarmAddress());
        assertEquals("Akkalkot", response.getVillage());
        assertEquals("Solapur", response.getDistrict());
        assertEquals("Maharashtra", response.getState());
        assertEquals("413216", response.getPinCode());
        assertEquals(createdAt, response.getCreatedAt());

        verify(userRepository).findByEmail("farmer@test.com");
        verify(farmerProfileRepository).findByUser_Id(1L);
    }

    // 2. Successfully update farmer profile
    @Test
    void updateProfileShouldUpdateAllFields() {

        createFarmerUser();

        FarmerProfile profile = mock(FarmerProfile.class);

        when(farmerProfileRepository.findByUser_Id(1L))
                .thenReturn(Optional.of(profile));

        FarmerProfileRequest request = new FarmerProfileRequest();

        request.setFarmName("Sunrise Farm");
        request.setFarmAddress("Main Road, Akkalkot");
        request.setVillage("Akkalkot");
        request.setDistrict("Solapur");
        request.setState("Maharashtra");
        request.setPinCode("413216");

        assertDoesNotThrow(() ->
                farmerProfileService.updateProfile(
                        "farmer@test.com", request
                )
        );

        verify(profile).setFarmName("Sunrise Farm");
        verify(profile).setFarmAddress("Main Road, Akkalkot");
        verify(profile).setVillage("Akkalkot");
        verify(profile).setDistrict("Solapur");
        verify(profile).setState("Maharashtra");
        verify(profile).setPinCode("413216");
    }

    // 3. Reject update when user does not exist
    @Test
    void updateProfileShouldRejectUnknownUser() {

        when(userRepository.findByEmail("unknown@test.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> farmerProfileService.updateProfile(
                        "unknown@test.com",
                        new FarmerProfileRequest()
                )
        );

        assertEquals("User not found", exception.getMessage());

        verifyNoInteractions(farmerProfileRepository);
    }

    // 4. Reject profile retrieval when user does not exist
    @Test
    void getProfileShouldRejectUnknownUser() {

        when(userRepository.findByEmail("unknown@test.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> farmerProfileService.getProfile("unknown@test.com")
        );

        assertEquals("User not found", exception.getMessage());

        verifyNoInteractions(farmerProfileRepository);
    }

    // 5. Reject profile update for non-farmer
    @Test
    void updateProfileShouldRejectNonFarmer() {

        User user = mock(User.class);

        when(userRepository.findByEmail("worker@test.com"))
                .thenReturn(Optional.of(user));

        when(user.getRoles()).thenReturn(Set.of(Role.WORKER));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> farmerProfileService.updateProfile(
                        "worker@test.com",
                        new FarmerProfileRequest()
                )
        );

        assertEquals(
                "Only farmers can update farmer profiles",
                exception.getMessage()
        );

        verifyNoInteractions(farmerProfileRepository);
    }

    // 6. Reject profile retrieval for non-farmer
    @Test
    void getProfileShouldRejectNonFarmer() {

        User user = mock(User.class);

        when(userRepository.findByEmail("worker@test.com"))
                .thenReturn(Optional.of(user));

        when(user.getRoles()).thenReturn(Set.of(Role.WORKER));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> farmerProfileService.getProfile("worker@test.com")
        );

        assertEquals(
                "Only farmers can access farmer profiles",
                exception.getMessage()
        );

        verifyNoInteractions(farmerProfileRepository);
    }

    // 7. Reject update when farmer profile does not exist
    @Test
    void updateProfileShouldRejectMissingFarmerProfile() {

        createFarmerUser();

        when(farmerProfileRepository.findByUser_Id(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> farmerProfileService.updateProfile(
                        "farmer@test.com",
                        new FarmerProfileRequest()
                )
        );

        assertEquals(
                "Farmer profile not found",
                exception.getMessage()
        );
    }

    // 8. Reject retrieval when farmer profile does not exist
    @Test
    void getProfileShouldRejectMissingFarmerProfile() {

        createFarmerUser();

        when(farmerProfileRepository.findByUser_Id(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> farmerProfileService.getProfile("farmer@test.com")
        );

        assertEquals(
                "Farmer profile not found",
                exception.getMessage()
        );
    }

    // Helper method to prepare a valid farmer user
    private User createFarmerUser() {

        User user = mock(User.class);

        when(userRepository.findByEmail("farmer@test.com"))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(1L);
        when(user.getRoles()).thenReturn(Set.of(Role.FARMER));

        return user;
    }
}
