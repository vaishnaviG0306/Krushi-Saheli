
package com.krushisaheli.marketplace.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.dto.JobResponse;
import com.krushisaheli.marketplace.dto.UpdateJobRequest;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.JobCategory;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobManagementServiceTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JobManagementService jobManagementService;

    private User farmer;
    private Job job;

    private static final String FARMER_EMAIL = "farmer@example.com";
    private static final Long FARMER_ID = 1L;
    private static final Long JOB_ID = 10L;

    @BeforeEach
    void setUp() {
        farmer = mock(User.class);
        job = mock(Job.class);
    }

    private void authenticateFarmer() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles()).thenReturn(Set.of(Role.FARMER));
    }

    private void mockOwnedJob(JobStatus status) {
        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getFarmer()).thenReturn(farmer);
        when(farmer.getId()).thenReturn(FARMER_ID);
        when(job.getStatus()).thenReturn(status);
    }

    private UpdateJobRequest validUpdateRequest() {
        return new UpdateJobRequest(
                "Updated Wheat Harvesting",
                "Harvesting wheat in the farm",
                JobCategory.HARVESTING,
                new BigDecimal("600.00"),
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(7),
                10,
                "Akkalkot",
                "Solapur",
                "Maharashtra",
                "413216"
        );
    }

    private void mockResponseFields() {
        when(job.getId()).thenReturn(JOB_ID);
        when(farmer.getFullName()).thenReturn("Test Farmer");
        when(job.getTitle()).thenReturn("Updated Wheat Harvesting");
        when(job.getDescription()).thenReturn("Harvesting wheat in the farm");
        when(job.getCategory()).thenReturn(JobCategory.HARVESTING);
        when(job.getWagePerDay()).thenReturn(new BigDecimal("600.00"));
        when(job.getStartDate()).thenReturn(LocalDate.now().plusDays(2));
        when(job.getEndDate()).thenReturn(LocalDate.now().plusDays(7));
        when(job.getRequiredWorkers()).thenReturn(10);
        when(job.getVacanciesFilled()).thenReturn(0);
        when(job.getVillage()).thenReturn("Akkalkot");
        when(job.getDistrict()).thenReturn("Solapur");
        when(job.getState()).thenReturn("Maharashtra");
        when(job.getPinCode()).thenReturn("413216");
        when(job.getStatus()).thenReturn(JobStatus.OPEN);
        when(job.getCreatedAt()).thenReturn(LocalDateTime.now());
    }

    // UPDATE JOB TESTS

    @Test
    void updateJobSuccessfully() {
        authenticateFarmer();
        mockOwnedJob(JobStatus.OPEN);
        when(job.getVacanciesFilled()).thenReturn(0);
        mockResponseFields();

        JobResponse response = jobManagementService.updateJob(
                JOB_ID,
                FARMER_EMAIL,
                validUpdateRequest()
        );

        assertNotNull(response);
        assertEquals(JOB_ID, response.getId());
        assertEquals("Updated Wheat Harvesting", response.getTitle());
        assertEquals(JobStatus.OPEN, response.getStatus());

        verify(jobRepository).findById(JOB_ID);
    }

    @Test
    void updateJobRejectsNonOpenJob() {
        authenticateFarmer();
        mockOwnedJob(JobStatus.CLOSED);

        assertThrows(IllegalArgumentException.class,
                () -> jobManagementService.updateJob(
                        JOB_ID, FARMER_EMAIL, validUpdateRequest()
                ));
    }

    @Test
    void updateJobRejectsEndDateBeforeStartDate() {
        authenticateFarmer();
        mockOwnedJob(JobStatus.OPEN);

        UpdateJobRequest request = new UpdateJobRequest(
                "Updated Job",
                "Job description",
                JobCategory.HARVESTING,
                new BigDecimal("500"),
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(2),
                10,
                "Akkalkot",
                "Solapur",
                "Maharashtra",
                "413216"
        );

        assertThrows(IllegalArgumentException.class,
                () -> jobManagementService.updateJob(
                        JOB_ID, FARMER_EMAIL, request
                ));
    }

    @Test
    void updateJobRejectsRequiredWorkersBelowFilledVacancies() {
        authenticateFarmer();
        mockOwnedJob(JobStatus.OPEN);
        when(job.getVacanciesFilled()).thenReturn(5);

        UpdateJobRequest request = new UpdateJobRequest(
                "Updated Job",
                "Job description",
                JobCategory.HARVESTING,
                new BigDecimal("500"),
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(7),
                3,
                "Akkalkot",
                "Solapur",
                "Maharashtra",
                "413216"
        );

        assertThrows(IllegalArgumentException.class,
                () -> jobManagementService.updateJob(
                        JOB_ID, FARMER_EMAIL, request
                ));
    }

    // AUTHORIZATION TESTS

    @Test
    void updateJobRejectsUnknownUser() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> jobManagementService.updateJob(
                        JOB_ID, FARMER_EMAIL, validUpdateRequest()
                ));
    }

    @Test
    void updateJobRejectsNonFarmer() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles()).thenReturn(Set.of(Role.WORKER));

        assertThrows(IllegalArgumentException.class,
                () -> jobManagementService.updateJob(
                        JOB_ID, FARMER_EMAIL, validUpdateRequest()
                ));
    }

    @Test
    void updateJobRejectsMissingJob() {
        authenticateFarmer();

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> jobManagementService.updateJob(
                        JOB_ID, FARMER_EMAIL, validUpdateRequest()
                ));
    }

    @Test
    void updateJobRejectsAnotherFarmersJob() {
        authenticateFarmer();

        User anotherFarmer = mock(User.class);

        when(farmer.getId()).thenReturn(FARMER_ID);

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getFarmer()).thenReturn(anotherFarmer);
        when(anotherFarmer.getId()).thenReturn(99L);

        assertThrows(IllegalArgumentException.class,
                () -> jobManagementService.updateJob(
                        JOB_ID, FARMER_EMAIL, validUpdateRequest()
                ));
    }

    // CLOSE JOB TESTS

    @Test
    void closeJobSuccessfully() {
        authenticateFarmer();
        mockOwnedJob(JobStatus.OPEN);

        jobManagementService.closeJob(JOB_ID, FARMER_EMAIL);

        verify(job).setStatus(JobStatus.CLOSED);
    }

    @Test
    void closeJobRejectsNonOpenJob() {
        authenticateFarmer();
        mockOwnedJob(JobStatus.CLOSED);

        assertThrows(IllegalArgumentException.class,
                () -> jobManagementService.closeJob(
                        JOB_ID, FARMER_EMAIL
                ));

        verify(job, never()).setStatus(any());
    }

    // CANCEL JOB TESTS

    @Test
    void cancelJobSuccessfully() {
        authenticateFarmer();
        mockOwnedJob(JobStatus.OPEN);

        jobManagementService.cancelJob(JOB_ID, FARMER_EMAIL);

        verify(job).setStatus(JobStatus.CANCELLED);
    }

    @Test
    void cancelJobRejectsAlreadyCancelledJob() {
        authenticateFarmer();
        mockOwnedJob(JobStatus.CANCELLED);

        assertThrows(IllegalArgumentException.class,
                () -> jobManagementService.cancelJob(
                        JOB_ID, FARMER_EMAIL
                ));

        verify(job, never()).setStatus(any());
    }

    @Test
    void cancelJobRejectsClosedJob() {
        authenticateFarmer();
        mockOwnedJob(JobStatus.CLOSED);

        assertThrows(IllegalArgumentException.class,
                () -> jobManagementService.cancelJob(
                        JOB_ID, FARMER_EMAIL
                ));

        verify(job, never()).setStatus(any());
    }

    @Test
    void cancelJobRejectsFilledJob() {
        authenticateFarmer();
        mockOwnedJob(JobStatus.FILLED);

        assertThrows(IllegalArgumentException.class,
                () -> jobManagementService.cancelJob(
                        JOB_ID, FARMER_EMAIL
                ));

        verify(job, never()).setStatus(any());
    }
}
