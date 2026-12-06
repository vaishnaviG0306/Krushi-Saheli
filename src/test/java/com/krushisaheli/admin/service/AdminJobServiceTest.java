
package com.krushisaheli.admin.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.marketplace.dto.JobResponse;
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

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminJobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private AdminActivityLogService activityLogService;

    @InjectMocks
    private AdminJobService adminJobService;

    private Job job;
    private User farmer;

    @BeforeEach
    void setUp() throws Exception {

        farmer = mock(User.class);

        job = new Job();

        Field idField = Job.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(job, 1L);

        job.setFarmer(farmer);
        job.setTitle("Wheat Harvesting");
        job.setDescription("Harvesting wheat crops");
        job.setCategory(JobCategory.HARVESTING);
        job.setWagePerDay(new BigDecimal("500.00"));
        job.setStartDate(LocalDate.of(2026, 12, 10));
        job.setEndDate(LocalDate.of(2026, 12, 15));
        job.setRequiredWorkers(5);
        job.setVacanciesFilled(0);
        job.setVillage("Akkalkot");
        job.setDistrict("Solapur");
        job.setState("Maharashtra");
        job.setPinCode("413216");
        job.setStatus(JobStatus.OPEN);
    }

    private void stubFarmerDetails() {
        when(farmer.getId()).thenReturn(10L);
        when(farmer.getFullName()).thenReturn("Test Farmer");
    }

    @Test
    void getAllJobsShouldReturnMappedJobResponses() {

        stubFarmerDetails();

        when(jobRepository.findAll()).thenReturn(List.of(job));

        List<JobResponse> responses = adminJobService.getAllJobs();

        assertEquals(1, responses.size());

        JobResponse response = responses.get(0);

        assertEquals(1L, response.getId());
        assertEquals(10L, response.getFarmerId());
        assertEquals("Test Farmer", response.getFarmerName());
        assertEquals("Wheat Harvesting", response.getTitle());
        assertEquals("Harvesting wheat crops", response.getDescription());
        assertEquals(JobCategory.HARVESTING, response.getCategory());
        assertEquals(new BigDecimal("500.00"), response.getWagePerDay());
        assertEquals(5, response.getRequiredWorkers());
        assertEquals(0, response.getVacanciesFilled());
        assertEquals("Akkalkot", response.getVillage());
        assertEquals(JobStatus.OPEN, response.getStatus());

        verify(jobRepository).findAll();
    }

    @Test
    void getAllJobsShouldReturnEmptyListWhenNoJobsExist() {

        when(jobRepository.findAll()).thenReturn(List.of());

        List<JobResponse> responses = adminJobService.getAllJobs();

        assertTrue(responses.isEmpty());

        verify(jobRepository).findAll();
    }

    @Test
    void getJobsByStatusShouldReturnMatchingJobs() {

        stubFarmerDetails();

        when(jobRepository.findByStatus(JobStatus.OPEN))
                .thenReturn(List.of(job));

        List<JobResponse> responses =
                adminJobService.getJobsByStatus(JobStatus.OPEN);

        assertEquals(1, responses.size());
        assertEquals(JobStatus.OPEN, responses.get(0).getStatus());

        verify(jobRepository).findByStatus(JobStatus.OPEN);
    }

    @Test
    void getJobsByStatusShouldReturnEmptyListWhenNoMatchingJobsExist() {

        when(jobRepository.findByStatus(JobStatus.CLOSED))
                .thenReturn(List.of());

        List<JobResponse> responses =
                adminJobService.getJobsByStatus(JobStatus.CLOSED);

        assertTrue(responses.isEmpty());

        verify(jobRepository).findByStatus(JobStatus.CLOSED);
    }

    @Test
    void getJobByIdShouldReturnJobWhenFound() {

        stubFarmerDetails();

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        JobResponse response = adminJobService.getJobById(1L);

        assertEquals(1L, response.getId());
        assertEquals("Wheat Harvesting", response.getTitle());
        assertEquals(JobStatus.OPEN, response.getStatus());

        verify(jobRepository).findById(1L);
    }

    @Test
    void getJobByIdShouldThrowExceptionWhenJobNotFound() {

        when(jobRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminJobService.getJobById(99L)
        );

        assertEquals("Job not found", exception.getMessage());

        verify(jobRepository).findById(99L);
    }

    @Test
    void updateJobStatusShouldSaveAndLogWhenStatusChanges() {

        stubFarmerDetails();

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        when(jobRepository.save(job)).thenReturn(job);

        JobResponse response =
                adminJobService.updateJobStatus(1L, JobStatus.CLOSED);

        assertEquals(JobStatus.CLOSED, response.getStatus());

        verify(jobRepository).save(job);

        verify(activityLogService).logActivity(
                eq("JOB_STATUS_CHANGED"),
                eq("JOB"),
                eq(1L),
                contains("OPEN to CLOSED")
        );
    }

    @Test
    void updateJobStatusShouldNotSaveOrLogWhenStatusIsUnchanged() {

        stubFarmerDetails();

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        JobResponse response =
                adminJobService.updateJobStatus(1L, JobStatus.OPEN);

        assertEquals(JobStatus.OPEN, response.getStatus());

        verify(jobRepository, never()).save(any(Job.class));
        verifyNoInteractions(activityLogService);
    }

    @Test
    void updateJobStatusShouldThrowExceptionWhenJobNotFound() {

        when(jobRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminJobService.updateJobStatus(99L, JobStatus.CLOSED)
        );

        assertEquals("Job not found", exception.getMessage());

        verify(jobRepository, never()).save(any(Job.class));
        verifyNoInteractions(activityLogService);
    }

    @Test
    void updateJobStatusShouldRejectNullStatus() {

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminJobService.updateJobStatus(1L, null)
        );

        assertEquals("Job status is required", exception.getMessage());

        verify(jobRepository, never()).save(any(Job.class));
        verifyNoInteractions(activityLogService);
    }

    @Test
    void updateJobStatusShouldPreventFilledJobFromBeingReopened() {

        job.setStatus(JobStatus.FILLED);
        job.setVacanciesFilled(5);

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminJobService.updateJobStatus(1L, JobStatus.OPEN)
        );

        assertEquals(
                "A filled job cannot be reopened through moderation",
                exception.getMessage()
        );

        verify(jobRepository, never()).save(any(Job.class));
        verifyNoInteractions(activityLogService);
    }

    @Test
    void updateJobStatusShouldPreventCancelledJobFromBeingReopened() {

        job.setStatus(JobStatus.CANCELLED);

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminJobService.updateJobStatus(1L, JobStatus.OPEN)
        );

        assertEquals(
                "A cancelled job cannot be reopened through moderation",
                exception.getMessage()
        );

        verify(jobRepository, never()).save(any(Job.class));
        verifyNoInteractions(activityLogService);
    }

    @Test
    void updateJobStatusShouldRejectFilledStatusWhenVacanciesRemain() {

        job.setVacanciesFilled(3);
        job.setRequiredWorkers(5);

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminJobService.updateJobStatus(1L, JobStatus.FILLED)
        );

        assertEquals(
                "Job cannot be marked FILLED until all vacancies are filled",
                exception.getMessage()
        );

        verify(jobRepository, never()).save(any(Job.class));
        verifyNoInteractions(activityLogService);
    }

    @Test
    void updateJobStatusShouldRejectOpenStatusWhenAllVacanciesAreFilled() {

        job.setVacanciesFilled(5);
        job.setRequiredWorkers(5);
        job.setStatus(JobStatus.CLOSED);

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminJobService.updateJobStatus(1L, JobStatus.OPEN)
        );

        assertEquals(
                "Job cannot be opened because all vacancies are filled",
                exception.getMessage()
        );

        verify(jobRepository, never()).save(any(Job.class));
        verifyNoInteractions(activityLogService);
    }

    @Test
    void updateJobStatusShouldAllowFilledStatusWhenAllVacanciesAreFilled() {

        stubFarmerDetails();

        job.setVacanciesFilled(5);
        job.setRequiredWorkers(5);

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        when(jobRepository.save(job)).thenReturn(job);

        JobResponse response =
                adminJobService.updateJobStatus(1L, JobStatus.FILLED);

        assertEquals(JobStatus.FILLED, response.getStatus());

        verify(jobRepository).save(job);

        verify(activityLogService).logActivity(
                eq("JOB_STATUS_CHANGED"),
                eq("JOB"),
                eq(1L),
                contains("OPEN to FILLED")
        );
    }
}
