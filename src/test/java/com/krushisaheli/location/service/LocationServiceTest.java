
package com.krushisaheli.location.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.location.dto.LocationRequest;
import com.krushisaheli.location.dto.LocationResponse;
import com.krushisaheli.location.entity.Location;
import com.krushisaheli.location.repository.LocationRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationServiceTest {

    private static final String EMAIL = "admin@example.com";

    private static final Long LOCATION_ID = 1L;

    private static final BigDecimal LATITUDE =
            new BigDecimal("17.6599");

    private static final BigDecimal LONGITUDE =
            new BigDecimal("75.9064");

    @Mock
    private LocationRepository locationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LocationService locationService;

    private User authenticateAdmin() {
        User admin = mock(User.class);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(admin));

        when(admin.getRoles())
                .thenReturn(Set.of(Role.ADMIN));

        return admin;
    }

    private User authenticateNonAdmin() {
        User user = mock(User.class);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(user.getRoles())
                .thenReturn(Set.of(Role.FARMER));

        return user;
    }

    private Location mockLocation() {
        Location location = mock(Location.class);

        when(location.getId()).thenReturn(LOCATION_ID);
        when(location.getVillage()).thenReturn("Akkalkot");
        when(location.getDistrict()).thenReturn("Solapur");
        when(location.getState()).thenReturn("Maharashtra");
        when(location.getPinCode()).thenReturn("413216");
        when(location.getLatitude()).thenReturn(LATITUDE);
        when(location.getLongitude()).thenReturn(LONGITUDE);
        when(location.isActive()).thenReturn(true);

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 1, 1, 10, 0);

        LocalDateTime updatedAt =
                LocalDateTime.of(2026, 1, 2, 10, 0);

        when(location.getCreatedAt()).thenReturn(createdAt);
        when(location.getUpdatedAt()).thenReturn(updatedAt);

        return location;
    }

    private void assertLocationResponse(LocationResponse response) {
        assertNotNull(response);
        assertEquals(LOCATION_ID, response.locationId());
        assertEquals("Akkalkot", response.village());
        assertEquals("Solapur", response.district());
        assertEquals("Maharashtra", response.state());
        assertEquals("413216", response.pinCode());
        assertEquals(LATITUDE, response.latitude());
        assertEquals(LONGITUDE, response.longitude());
        assertTrue(response.active());
        assertNotNull(response.createdAt());
        assertNotNull(response.updatedAt());
    }

    // ---------------------------------------------------------
    // CREATE LOCATION
    // ---------------------------------------------------------

    @Test
    void createLocationSuccessfullyAsAdmin() {

        authenticateAdmin();

        LocationRequest request = new LocationRequest(
                " Akkalkot ",
                " Solapur ",
                " Maharashtra ",
                " 413216 ",
                LATITUDE,
                LONGITUDE
        );

        when(locationRepository
                .existsByVillageIgnoreCaseAndDistrictIgnoreCaseAndStateIgnoreCaseAndPinCode(
                        "Akkalkot",
                        "Solapur",
                        "Maharashtra",
                        "413216"
                ))
                .thenReturn(false);

        when(locationRepository.save(any(Location.class)))
                .thenAnswer(invocation -> {
                    Location location = invocation.getArgument(0);
                    return location;
                });

        LocationResponse response =
                locationService.createLocation(request, EMAIL);

        assertNotNull(response);
        assertEquals("Akkalkot", response.village());
        assertEquals("Solapur", response.district());
        assertEquals("Maharashtra", response.state());
        assertEquals("413216", response.pinCode());
        assertEquals(LATITUDE, response.latitude());
        assertEquals(LONGITUDE, response.longitude());
        assertTrue(response.active());

        ArgumentCaptor<Location> captor =
                ArgumentCaptor.forClass(Location.class);

        verify(locationRepository).save(captor.capture());

        Location savedLocation = captor.getValue();

        assertEquals("Akkalkot", savedLocation.getVillage());
        assertEquals("Solapur", savedLocation.getDistrict());
        assertEquals("Maharashtra", savedLocation.getState());
        assertEquals("413216", savedLocation.getPinCode());
        assertEquals(LATITUDE, savedLocation.getLatitude());
        assertEquals(LONGITUDE, savedLocation.getLongitude());
        assertTrue(savedLocation.isActive());
    }

    @Test
    void createLocationRejectsDuplicateLocation() {

        authenticateAdmin();

        LocationRequest request = new LocationRequest(
                "Akkalkot",
                "Solapur",
                "Maharashtra",
                "413216",
                LATITUDE,
                LONGITUDE
        );

        when(locationRepository
                .existsByVillageIgnoreCaseAndDistrictIgnoreCaseAndStateIgnoreCaseAndPinCode(
                        "Akkalkot",
                        "Solapur",
                        "Maharashtra",
                        "413216"
                ))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> locationService.createLocation(request, EMAIL)
        );

        verify(locationRepository, never()).save(any(Location.class));
    }

    @Test
    void createLocationRejectsUnknownUser() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        LocationRequest request = new LocationRequest(
                "Akkalkot",
                "Solapur",
                "Maharashtra",
                "413216",
                LATITUDE,
                LONGITUDE
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> locationService.createLocation(request, EMAIL)
        );

        verifyNoInteractions(locationRepository);
    }

    @Test
    void createLocationRejectsNonAdminUser() {

        authenticateNonAdmin();

        LocationRequest request = new LocationRequest(
                "Akkalkot",
                "Solapur",
                "Maharashtra",
                "413216",
                LATITUDE,
                LONGITUDE
        );

        assertThrows(
                AccessDeniedException.class,
                () -> locationService.createLocation(request, EMAIL)
        );

        verifyNoInteractions(locationRepository);
    }

    // ---------------------------------------------------------
    // SEARCH BY VILLAGE
    // ---------------------------------------------------------

    @Test
    void searchByVillageSuccessfully() {

        Location location = mockLocation();

        when(locationRepository
                .findByVillageContainingIgnoreCaseAndActiveTrue("Akkalkot"))
                .thenReturn(List.of(location));

        List<LocationResponse> responses =
                locationService.searchByVillage(" Akkalkot ");

        assertEquals(1, responses.size());
        assertLocationResponse(responses.get(0));

        verify(locationRepository)
                .findByVillageContainingIgnoreCaseAndActiveTrue("Akkalkot");
    }

    @Test
    void searchByVillageReturnsEmptyList() {

        when(locationRepository
                .findByVillageContainingIgnoreCaseAndActiveTrue("Unknown"))
                .thenReturn(List.of());

        List<LocationResponse> responses =
                locationService.searchByVillage(" Unknown ");

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    // ---------------------------------------------------------
    // SEARCH BY DISTRICT
    // ---------------------------------------------------------

    @Test
    void searchByDistrictSuccessfully() {

        Location location = mockLocation();

        when(locationRepository
                .findByDistrictIgnoreCaseAndActiveTrue("Solapur"))
                .thenReturn(List.of(location));

        List<LocationResponse> responses =
                locationService.searchByDistrict(" Solapur ");

        assertEquals(1, responses.size());
        assertLocationResponse(responses.get(0));

        verify(locationRepository)
                .findByDistrictIgnoreCaseAndActiveTrue("Solapur");
    }

    // ---------------------------------------------------------
    // SEARCH BY STATE
    // ---------------------------------------------------------

    @Test
    void searchByStateSuccessfully() {

        Location location = mockLocation();

        when(locationRepository
                .findByStateIgnoreCaseAndActiveTrue("Maharashtra"))
                .thenReturn(List.of(location));

        List<LocationResponse> responses =
                locationService.searchByState(" Maharashtra ");

        assertEquals(1, responses.size());
        assertLocationResponse(responses.get(0));

        verify(locationRepository)
                .findByStateIgnoreCaseAndActiveTrue("Maharashtra");
    }

    // ---------------------------------------------------------
    // SEARCH BY PIN CODE
    // ---------------------------------------------------------

    @Test
    void searchByPinCodeSuccessfully() {

        Location location = mockLocation();

        when(locationRepository
                .findByPinCodeAndActiveTrue("413216"))
                .thenReturn(List.of(location));

        List<LocationResponse> responses =
                locationService.searchByPinCode(" 413216 ");

        assertEquals(1, responses.size());
        assertLocationResponse(responses.get(0));

        verify(locationRepository)
                .findByPinCodeAndActiveTrue("413216");
    }

    // ---------------------------------------------------------
    // SEARCH BY DISTRICT AND STATE
    // ---------------------------------------------------------

    @Test
    void searchByDistrictAndStateSuccessfully() {

        Location location = mockLocation();

        when(locationRepository
                .findByDistrictIgnoreCaseAndStateIgnoreCaseAndActiveTrue(
                        "Solapur",
                        "Maharashtra"
                ))
                .thenReturn(List.of(location));

        List<LocationResponse> responses =
                locationService.searchByDistrictAndState(
                        " Solapur ",
                        " Maharashtra "
                );

        assertEquals(1, responses.size());
        assertLocationResponse(responses.get(0));

        verify(locationRepository)
                .findByDistrictIgnoreCaseAndStateIgnoreCaseAndActiveTrue(
                        "Solapur",
                        "Maharashtra"
                );
    }

    // ---------------------------------------------------------
    // GET LOCATION BY ID
    // ---------------------------------------------------------

    @Test
    void getLocationByIdSuccessfully() {

        Location location = mockLocation();

        when(locationRepository.findByIdAndActiveTrue(LOCATION_ID))
                .thenReturn(Optional.of(location));

        LocationResponse response =
                locationService.getLocationById(LOCATION_ID);

        assertLocationResponse(response);
    }

    @Test
    void getLocationByIdRejectsUnknownLocation() {

        when(locationRepository.findByIdAndActiveTrue(LOCATION_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> locationService.getLocationById(LOCATION_ID)
        );
    }

    // ---------------------------------------------------------
    // DEACTIVATE LOCATION
    // ---------------------------------------------------------

    @Test
    void deactivateLocationSuccessfullyAsAdmin() {

        authenticateAdmin();

        Location location = mockLocation();

        when(locationRepository.findByIdAndActiveTrue(LOCATION_ID))
                .thenReturn(Optional.of(location));

        LocationResponse response =
                locationService.deactivateLocation(LOCATION_ID, EMAIL);

        assertNotNull(response);
        assertEquals(LOCATION_ID, response.locationId());

        verify(location).setActive(false);
    }

    @Test
    void deactivateLocationRejectsUnknownLocation() {

        authenticateAdmin();

        when(locationRepository.findByIdAndActiveTrue(LOCATION_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> locationService.deactivateLocation(LOCATION_ID, EMAIL)
        );

        verify(locationRepository)
                .findByIdAndActiveTrue(LOCATION_ID);
    }

    @Test
    void deactivateLocationRejectsNonAdminUser() {

        authenticateNonAdmin();

        assertThrows(
                AccessDeniedException.class,
                () -> locationService.deactivateLocation(LOCATION_ID, EMAIL)
        );

        verifyNoInteractions(locationRepository);
    }

    @Test
    void deactivateLocationRejectsUnknownUser() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> locationService.deactivateLocation(LOCATION_ID, EMAIL)
        );

        verifyNoInteractions(locationRepository);
    }
}
