
package com.krushisaheli.admin.service;

import com.krushisaheli.admin.dto.AdminApplicationResponse;
import com.krushisaheli.employment.application.JobApplication;
import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.ApplicationStatus;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminApplicationServiceTest {

    @Mock
    private JobApplicationRepository applicationRepository;

    @InjectMocks
    private AdminApplicationService adminApplicationService;

    @Test
    void getAllApplications_shouldReturnMappedApplications() {

        // Arrange
        JobApplication application1 = createApplication(
                1L,
                10L,
                "Wheat Harvesting",
                100L,
                "Farmer One",
                200L,
                "Worker One",
                ApplicationStatus.PENDING,
                "I have harvesting experience.",
                LocalDateTime.of(2026, 12, 1, 10, 0),
                LocalDateTime.of(2026, 12, 1, 10, 0)
        );

        JobApplication application2 = createApplication(
                2L,
                20L,
                "Vegetable Harvesting",
                101L,
                "Farmer Two",
                201L,
                "Worker Two",
                ApplicationStatus.ACCEPTED,
                "I am available for this job.",
                LocalDateTime.of(2026, 12, 2, 11, 0),
                LocalDateTime.of(2026, 12, 3, 12, 0)
        );

        when(applicationRepository.findAll())
                .thenReturn(List.of(application1, application2));

        // Act
        List<AdminApplicationResponse> responses =
                adminApplicationService.getAllApplications();

        // Assert
        assertEquals(2, responses.size());

        assertAll(
                () -> assertEquals(1L, responses.get(0).applicationId()),
                () -> assertEquals(10L, responses.get(0).jobId()),
                () -> assertEquals(
                        "Wheat Harvesting",
                        responses.get(0).jobTitle()
                ),
                () -> assertEquals(100L, responses.get(0).farmerId()),
                () -> assertEquals(
                        "Farmer One",
                        responses.get(0).farmerName()
                ),
                () -> assertEquals(200L, responses.get(0).workerId()),
                () -> assertEquals(
                        "Worker One",
                        responses.get(0).workerName()
                ),
                () -> assertEquals(
                        ApplicationStatus.PENDING,
                        responses.get(0).status()
                ),
                () -> assertEquals(
                        "I have harvesting experience.",
                        responses.get(0).coverMessage()
                ),
                () -> assertEquals(
                        LocalDateTime.of(2026, 12, 1, 10, 0),
                        responses.get(0).appliedAt()
                ),
                () -> assertEquals(
                        LocalDateTime.of(2026, 12, 1, 10, 0),
                        responses.get(0).updatedAt()
                ),

                () -> assertEquals(2L, responses.get(1).applicationId()),
                () -> assertEquals(
                        ApplicationStatus.ACCEPTED,
                        responses.get(1).status()
                ),
                () -> assertEquals(
                        "Vegetable Harvesting",
                        responses.get(1).jobTitle()
                )
        );

        verify(applicationRepository).findAll();
    }

    @Test
    void getAllApplications_shouldReturnEmptyListWhenNoApplicationsExist() {

        // Arrange
        when(applicationRepository.findAll())
                .thenReturn(List.of());

        // Act
        List<AdminApplicationResponse> responses =
                adminApplicationService.getAllApplications();

        // Assert
        assertEquals(0, responses.size());

        verify(applicationRepository).findAll();
    }

    @Test
    void getApplicationsByStatus_shouldReturnMappedApplications() {

        // Arrange
        JobApplication application = createApplication(
                3L,
                30L,
                "Cotton Harvesting",
                300L,
                "Farmer Three",
                400L,
                "Worker Three",
                ApplicationStatus.PENDING,
                "I can start immediately.",
                LocalDateTime.of(2026, 12, 4, 9, 0),
                LocalDateTime.of(2026, 12, 4, 9, 30)
        );

        when(applicationRepository.findByStatusOrderByAppliedAtDesc(
                ApplicationStatus.PENDING
        )).thenReturn(List.of(application));

        // Act
        List<AdminApplicationResponse> responses =
                adminApplicationService.getApplicationsByStatus(
                        ApplicationStatus.PENDING
                );

        // Assert
        assertEquals(1, responses.size());

        assertAll(
                () -> assertEquals(3L, responses.get(0).applicationId()),
                () -> assertEquals(
                        "Cotton Harvesting",
                        responses.get(0).jobTitle()
                ),
                () -> assertEquals(
                        ApplicationStatus.PENDING,
                        responses.get(0).status()
                ),
                () -> assertEquals(
                        "I can start immediately.",
                        responses.get(0).coverMessage()
                )
        );

        verify(applicationRepository)
                .findByStatusOrderByAppliedAtDesc(
                        ApplicationStatus.PENDING
                );
    }

    @Test
    void getApplicationsByStatus_shouldReturnEmptyListWhenNoMatchesExist() {

        // Arrange
        when(applicationRepository.findByStatusOrderByAppliedAtDesc(
                ApplicationStatus.ACCEPTED
        )).thenReturn(List.of());

        // Act
        List<AdminApplicationResponse> responses =
                adminApplicationService.getApplicationsByStatus(
                        ApplicationStatus.ACCEPTED
                );

        // Assert
        assertEquals(0, responses.size());

        verify(applicationRepository)
                .findByStatusOrderByAppliedAtDesc(
                        ApplicationStatus.ACCEPTED
                );
    }

    @Test
    void getApplicationsByStatus_shouldThrowExceptionWhenStatusIsNull() {

        // Act and Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminApplicationService.getApplicationsByStatus(null)
        );

        assertEquals(
                "Application status is required",
                exception.getMessage()
        );

        verifyNoInteractions(applicationRepository);
    }

    @Test
    void getApplicationById_shouldReturnMappedApplication() {

        // Arrange
        JobApplication application = createApplication(
                5L,
                50L,
                "Rice Harvesting",
                500L,
                "Farmer Five",
                600L,
                "Worker Five",
                ApplicationStatus.ACCEPTED,
                "Experienced agricultural worker.",
                LocalDateTime.of(2026, 12, 5, 8, 0),
                LocalDateTime.of(2026, 12, 5, 9, 0)
        );

        when(applicationRepository.findById(5L))
                .thenReturn(Optional.of(application));

        // Act
        AdminApplicationResponse response =
                adminApplicationService.getApplicationById(5L);

        // Assert
        assertAll(
                () -> assertEquals(5L, response.applicationId()),
                () -> assertEquals(50L, response.jobId()),
                () -> assertEquals(
                        "Rice Harvesting",
                        response.jobTitle()
                ),
                () -> assertEquals(500L, response.farmerId()),
                () -> assertEquals(
                        "Farmer Five",
                        response.farmerName()
                ),
                () -> assertEquals(600L, response.workerId()),
                () -> assertEquals(
                        "Worker Five",
                        response.workerName()
                ),
                () -> assertEquals(
                        ApplicationStatus.ACCEPTED,
                        response.status()
                ),
                () -> assertEquals(
                        "Experienced agricultural worker.",
                        response.coverMessage()
                ),
                () -> assertEquals(
                        LocalDateTime.of(2026, 12, 5, 8, 0),
                        response.appliedAt()
                ),
                () -> assertEquals(
                        LocalDateTime.of(2026, 12, 5, 9, 0),
                        response.updatedAt()
                )
        );

        verify(applicationRepository).findById(5L);
    }

    @Test
    void getApplicationById_shouldThrowExceptionWhenApplicationDoesNotExist() {

        // Arrange
        when(applicationRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act and Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminApplicationService.getApplicationById(999L)
        );

        assertEquals(
                "Application not found",
                exception.getMessage()
        );

        verify(applicationRepository).findById(999L);
    }

    private JobApplication createApplication(
            Long applicationId,
            Long jobId,
            String jobTitle,
            Long farmerId,
            String farmerName,
            Long workerId,
            String workerName,
            ApplicationStatus status,
            String coverMessage,
            LocalDateTime appliedAt,
            LocalDateTime updatedAt) {

        User farmer = mock(User.class);
        when(farmer.getId()).thenReturn(farmerId);
        when(farmer.getFullName()).thenReturn(farmerName);

        User worker = mock(User.class);
        when(worker.getId()).thenReturn(workerId);
        when(worker.getFullName()).thenReturn(workerName);

        Job job = mock(Job.class);
        when(job.getId()).thenReturn(jobId);
        when(job.getTitle()).thenReturn(jobTitle);
        when(job.getFarmer()).thenReturn(farmer);

        JobApplication application = mock(JobApplication.class);
        when(application.getId()).thenReturn(applicationId);
        when(application.getJob()).thenReturn(job);
        when(application.getWorker()).thenReturn(worker);
        when(application.getStatus()).thenReturn(status);
        when(application.getCoverMessage()).thenReturn(coverMessage);
        when(application.getAppliedAt()).thenReturn(appliedAt);
        when(application.getUpdatedAt()).thenReturn(updatedAt);

        return application;
    }
}
