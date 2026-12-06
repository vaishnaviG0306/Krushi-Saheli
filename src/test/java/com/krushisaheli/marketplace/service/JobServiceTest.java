
package com.krushisaheli.marketplace.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.dto.JobRequest;
import com.krushisaheli.marketplace.dto.JobResponse;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.JobCategory;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JobService jobService;

    private JobRequest request;

    private static final String FARMER_EMAIL = "farmer@example.com";

    @BeforeEach
    void setUp() {
        request = new JobRequest();
        request.setTitle("Wheat Harvesting");
        request.setDescription("Harvest wheat from the agricultural field");
        request.setCategory(JobCategory.HARVESTING);
        request.setWagePerDay(new BigDecimal("500.00"));
        request.setStartDate(LocalDate.now().plusDays(5));
        request.setEndDate(LocalDate.now().plusDays(10));
        request.setRequiredWorkers(10);
        request.setVillage("Akkalkot");
        request.setDistrict("Solapur");
        request.setState("Maharashtra");
        request.setPinCode("413216");
    }

    private User mockFarmer() {
        User farmer = mock(User.class);
        when(farmer.getRoles()).thenReturn(Set.of(Role.FARMER));
        return farmer;
    }

    private void authenticateFarmer(User farmer) {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));
    }

    @Test
    void createJobSuccessfully() {
        User farmer = mockFarmer();
        when(farmer.getId()).thenReturn(1L);
        when(farmer.getFullName()).thenReturn("Test Farmer");
        authenticateFarmer(farmer);

        when(jobRepository.save(any(Job.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        JobResponse response = jobService.createJob(FARMER_EMAIL, request);

        assertNotNull(response);
        assertEquals(1L, response.getFarmerId());
        assertEquals("Test Farmer", response.getFarmerName());
        assertEquals("Wheat Harvesting", response.getTitle());
        assertEquals(JobCategory.HARVESTING, response.getCategory());
        assertEquals(new BigDecimal("500.00"), response.getWagePerDay());
        assertEquals(10, response.getRequiredWorkers());
        assertEquals(0, response.getVacanciesFilled());
        assertEquals(JobStatus.OPEN, response.getStatus());

        verify(jobRepository).save(any(Job.class));
    }

    @Test
    void createJobStoresCorrectFarmerAndDetails() {
        User farmer = mockFarmer();
        when(farmer.getId()).thenReturn(1L);
        when(farmer.getFullName()).thenReturn("Test Farmer");
        authenticateFarmer(farmer);

        when(jobRepository.save(any(Job.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        jobService.createJob(FARMER_EMAIL, request);

        ArgumentCaptor<Job> captor = ArgumentCaptor.forClass(Job.class);
        verify(jobRepository).save(captor.capture());

        Job savedJob = captor.getValue();

        assertSame(farmer, savedJob.getFarmer());
        assertEquals(request.getTitle(), savedJob.getTitle());
        assertEquals(request.getDescription(), savedJob.getDescription());
        assertEquals(request.getCategory(), savedJob.getCategory());
        assertEquals(request.getWagePerDay(), savedJob.getWagePerDay());
        assertEquals(request.getStartDate(), savedJob.getStartDate());
        assertEquals(request.getEndDate(), savedJob.getEndDate());
        assertEquals(request.getRequiredWorkers(), savedJob.getRequiredWorkers());
        assertEquals(0, savedJob.getVacanciesFilled());
        assertEquals("Akkalkot", savedJob.getVillage());
        assertEquals("Solapur", savedJob.getDistrict());
        assertEquals("Maharashtra", savedJob.getState());
        assertEquals("413216", savedJob.getPinCode());
        assertEquals(JobStatus.OPEN, savedJob.getStatus());
    }

    @Test
    void createJobRejectsEndDateBeforeStartDate() {
        User farmer = mockFarmer();
        authenticateFarmer(farmer);

        request.setStartDate(LocalDate.now().plusDays(10));
        request.setEndDate(LocalDate.now().plusDays(5));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> jobService.createJob(FARMER_EMAIL, request)
        );

        assertEquals(
                "End date cannot be before start date",
                exception.getMessage()
        );

        verify(jobRepository, never()).save(any(Job.class));
    }

    @Test
    void createJobRejectsUnknownUser() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> jobService.createJob(FARMER_EMAIL, request)
        );

        assertEquals("User not found", exception.getMessage());
        verify(jobRepository, never()).save(any(Job.class));
    }

    @Test
    void workerCannotCreateJob() {
        User worker = mock(User.class);
        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(worker));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> jobService.createJob(FARMER_EMAIL, request)
        );

        assertEquals(
                "Only farmers can perform this operation",
                exception.getMessage()
        );

        verify(jobRepository, never()).save(any(Job.class));
    }

    @Test
    void adminCannotCreateJobThroughFarmerOperation() {
        User admin = mock(User.class);
        when(admin.getRoles()).thenReturn(Set.of(Role.ADMIN));

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(admin));

        assertThrows(
                IllegalArgumentException.class,
                () -> jobService.createJob(FARMER_EMAIL, request)
        );

        verify(jobRepository, never()).save(any(Job.class));
    }

    @Test
    void getJobByIdSuccessfully() {
        Job job = mockJob(5L);

        when(jobRepository.findById(5L))
                .thenReturn(Optional.of(job));

        JobResponse response = jobService.getJobById(5L);

        assertNotNull(response);
        assertEquals(5L, response.getId());
        assertEquals(1L, response.getFarmerId());
        assertEquals("Test Farmer", response.getFarmerName());
        assertEquals("Wheat Harvesting", response.getTitle());
        assertEquals(JobStatus.OPEN, response.getStatus());
    }

    @Test
    void getJobByIdRejectsNonexistentJob() {
        when(jobRepository.findById(99L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> jobService.getJobById(99L)
        );

        assertEquals("Job not found", exception.getMessage());
    }

    @Test
    void getMyJobsSuccessfully() {
        User farmer = mockFarmer();
        when(farmer.getId()).thenReturn(1L);
        authenticateFarmer(farmer);

        Job firstJob = mockJob(1L);
        Job secondJob = mockJob(2L);

        when(jobRepository.findByFarmer_Id(1L))
                .thenReturn(List.of(firstJob, secondJob));

        List<JobResponse> responses =
                jobService.getMyJobs(FARMER_EMAIL);

        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).getId());
        assertEquals(2L, responses.get(1).getId());

        verify(jobRepository).findByFarmer_Id(1L);
    }

    @Test
    void getMyJobsReturnsEmptyListWhenFarmerHasNoJobs() {
        User farmer = mockFarmer();
        when(farmer.getId()).thenReturn(1L);
        authenticateFarmer(farmer);

        when(jobRepository.findByFarmer_Id(1L))
                .thenReturn(List.of());

        List<JobResponse> responses =
                jobService.getMyJobs(FARMER_EMAIL);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    private Job mockJob(Long id) {
        User farmer = mock(User.class);
        when(farmer.getId()).thenReturn(1L);
        when(farmer.getFullName()).thenReturn("Test Farmer");

        Job job = mock(Job.class);

        when(job.getId()).thenReturn(id);
        when(job.getFarmer()).thenReturn(farmer);
        when(job.getTitle()).thenReturn("Wheat Harvesting");
        when(job.getDescription()).thenReturn("Harvest wheat");
        when(job.getCategory()).thenReturn(JobCategory.HARVESTING);
        when(job.getWagePerDay()).thenReturn(new BigDecimal("500.00"));
        when(job.getStartDate()).thenReturn(LocalDate.now().plusDays(5));
        when(job.getEndDate()).thenReturn(LocalDate.now().plusDays(10));
        when(job.getRequiredWorkers()).thenReturn(10);
        when(job.getVacanciesFilled()).thenReturn(0);
        when(job.getVillage()).thenReturn("Akkalkot");
        when(job.getDistrict()).thenReturn("Solapur");
        when(job.getState()).thenReturn("Maharashtra");
        when(job.getPinCode()).thenReturn("413216");
        when(job.getStatus()).thenReturn(JobStatus.OPEN);

        return job;
    }
}
