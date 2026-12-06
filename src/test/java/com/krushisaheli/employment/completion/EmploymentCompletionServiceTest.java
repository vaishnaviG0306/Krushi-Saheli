
package com.krushisaheli.employment.completion;

import com.krushisaheli.employment.application.JobApplication;
import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.ApplicationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmploymentCompletionServiceTest {

    private static final String FARMER_EMAIL = "farmer@test.com";
    private static final String WORKER_EMAIL = "worker@test.com";
    private static final String ADMIN_EMAIL = "admin@test.com";

    private static final Long FARMER_ID = 10L;
    private static final Long WORKER_ID = 20L;
    private static final Long APPLICATION_ID = 30L;
    private static final Long JOB_ID = 40L;

    @Mock
    private EmploymentCompletionRepository completionRepository;

    @Mock
    private JobApplicationRepository applicationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EmploymentCompletionService completionService;

    private User farmer;
    private User worker;
    private User admin;
    private JobApplication application;
    private Job job;

    @BeforeEach
    void setUp() {
        farmer = mock(User.class);
        worker = mock(User.class);
        admin = mock(User.class);

        application = mock(JobApplication.class);
        job = mock(Job.class);
    }

    private void authenticateFarmer() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getId()).thenReturn(FARMER_ID);
        when(farmer.getRoles()).thenReturn(Set.of(Role.FARMER));

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID, FARMER_ID
        )).thenReturn(Optional.of(application));
    }

    private void authenticateWorker() {
        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));

        when(worker.getId()).thenReturn(WORKER_ID);
        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));

        when(applicationRepository.findByIdAndWorker_Id(
                APPLICATION_ID, WORKER_ID
        )).thenReturn(Optional.of(application));
    }

    private void stubResponseGraph() {
        when(application.getId()).thenReturn(APPLICATION_ID);
        when(application.getJob()).thenReturn(job);
        when(application.getWorker()).thenReturn(worker);

        when(job.getId()).thenReturn(JOB_ID);
        when(job.getTitle()).thenReturn("Wheat Harvesting");
        when(job.getFarmer()).thenReturn(farmer);

        when(farmer.getId()).thenReturn(FARMER_ID);
        when(worker.getId()).thenReturn(WORKER_ID);
    }

    private EmploymentCompletion newCompletion() {
        EmploymentCompletion completion = new EmploymentCompletion();
        completion.setApplication(application);
        return completion;
    }

    private void stubSavedCompletion() {
        when(completionRepository.save(any(EmploymentCompletion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void farmerCanConfirmCompletion() {
        authenticateFarmer();
        stubResponseGraph();

        when(application.getStatus()).thenReturn(ApplicationStatus.ACCEPTED);
        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.empty());

        stubSavedCompletion();

        EmploymentCompletionResponse response =
                completionService.confirmCompletion(
                        new EmploymentCompletionRequest(APPLICATION_ID),
                        FARMER_EMAIL
                );

        assertEquals(APPLICATION_ID, response.applicationId());
        assertEquals(JOB_ID, response.jobId());
        assertEquals("Wheat Harvesting", response.jobTitle());
        assertEquals(WORKER_ID, response.workerId());
        assertEquals(FARMER_ID, response.farmerId());
        assertEquals(
                EmploymentCompletionStatus.FARMER_CONFIRMED,
                response.status()
        );
        assertNotNull(response.farmerConfirmedAt());
        assertNull(response.workerConfirmedAt());
        assertNull(response.completedAt());

        verify(completionRepository).save(any(EmploymentCompletion.class));
    }

    @Test
    void workerCanConfirmCompletion() {
        authenticateWorker();
        stubResponseGraph();

        when(application.getStatus()).thenReturn(ApplicationStatus.ACCEPTED);
        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.empty());

        stubSavedCompletion();

        EmploymentCompletionResponse response =
                completionService.confirmCompletion(
                        new EmploymentCompletionRequest(APPLICATION_ID),
                        WORKER_EMAIL
                );

        assertEquals(
                EmploymentCompletionStatus.WORKER_CONFIRMED,
                response.status()
        );
        assertNull(response.farmerConfirmedAt());
        assertNotNull(response.workerConfirmedAt());
        assertNull(response.completedAt());

        verify(completionRepository).save(any(EmploymentCompletion.class));
    }

    @Test
    void secondConfirmationMarksEmploymentCompleted() {
        authenticateWorker();
        stubResponseGraph();

        when(application.getStatus()).thenReturn(ApplicationStatus.ACCEPTED);

        EmploymentCompletion existing = newCompletion();
        existing.setFarmerConfirmedAt(LocalDateTime.now().minusMinutes(5));

        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.of(existing));

        stubSavedCompletion();

        EmploymentCompletionResponse response =
                completionService.confirmCompletion(
                        new EmploymentCompletionRequest(APPLICATION_ID),
                        WORKER_EMAIL
                );

        assertEquals(EmploymentCompletionStatus.COMPLETED, response.status());
        assertNotNull(response.farmerConfirmedAt());
        assertNotNull(response.workerConfirmedAt());
        assertNotNull(response.completedAt());

        verify(completionRepository).save(existing);
    }

    @Test
    void farmerSecondConfirmationMarksEmploymentCompleted() {
        authenticateFarmer();
        stubResponseGraph();

        when(application.getStatus()).thenReturn(ApplicationStatus.ACCEPTED);

        EmploymentCompletion existing = newCompletion();
        existing.setWorkerConfirmedAt(LocalDateTime.now().minusMinutes(5));

        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.of(existing));

        stubSavedCompletion();

        EmploymentCompletionResponse response =
                completionService.confirmCompletion(
                        new EmploymentCompletionRequest(APPLICATION_ID),
                        FARMER_EMAIL
                );

        assertEquals(EmploymentCompletionStatus.COMPLETED, response.status());
        assertNotNull(response.farmerConfirmedAt());
        assertNotNull(response.workerConfirmedAt());
        assertNotNull(response.completedAt());
    }

    @Test
    void existingCompletionRecordIsReused() {
        authenticateFarmer();
        stubResponseGraph();

        when(application.getStatus()).thenReturn(ApplicationStatus.ACCEPTED);

        EmploymentCompletion existing = newCompletion();

        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.of(existing));

        stubSavedCompletion();

        EmploymentCompletionResponse response =
                completionService.confirmCompletion(
                        new EmploymentCompletionRequest(APPLICATION_ID),
                        FARMER_EMAIL
                );

        assertNotNull(response);
        verify(completionRepository).findByApplication_Id(APPLICATION_ID);
        verify(completionRepository).save(existing);
        assertNull(response.workerConfirmedAt());
    }

    @Test
    void farmerCannotConfirmTwice() {
        authenticateFarmer();

        when(application.getId()).thenReturn(APPLICATION_ID);
        when(application.getStatus()).thenReturn(ApplicationStatus.ACCEPTED);

        EmploymentCompletion existing = newCompletion();
        existing.setFarmerConfirmedAt(LocalDateTime.now());

        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.of(existing));

        assertThrows(
                IllegalArgumentException.class,
                () -> completionService.confirmCompletion(
                        new EmploymentCompletionRequest(APPLICATION_ID),
                        FARMER_EMAIL
                )
        );

        verify(completionRepository, never()).save(any(EmploymentCompletion.class));
    }

    @Test
    void workerCannotConfirmTwice() {
        authenticateWorker();

        when(application.getId()).thenReturn(APPLICATION_ID);
        when(application.getStatus()).thenReturn(ApplicationStatus.ACCEPTED);

        EmploymentCompletion existing = newCompletion();
        existing.setWorkerConfirmedAt(LocalDateTime.now());

        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.of(existing));

        assertThrows(
                IllegalArgumentException.class,
                () -> completionService.confirmCompletion(
                        new EmploymentCompletionRequest(APPLICATION_ID),
                        WORKER_EMAIL
                )
        );

        verify(completionRepository, never()).save(any(EmploymentCompletion.class));
    }

    @Test
    void nonAcceptedApplicationCannotBeCompleted() {
        authenticateFarmer();

        when(application.getStatus()).thenReturn(ApplicationStatus.PENDING);

        assertThrows(
                IllegalArgumentException.class,
                () -> completionService.confirmCompletion(
                        new EmploymentCompletionRequest(APPLICATION_ID),
                        FARMER_EMAIL
                )
        );

        verify(completionRepository, never()).findByApplication_Id(any());
        verify(completionRepository, never()).save(any(EmploymentCompletion.class));
    }

    @Test
    void farmerCannotConfirmAnotherFarmersApplication() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getId()).thenReturn(FARMER_ID);
        when(farmer.getRoles()).thenReturn(Set.of(Role.FARMER));

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID, FARMER_ID
        )).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> completionService.confirmCompletion(
                        new EmploymentCompletionRequest(APPLICATION_ID),
                        FARMER_EMAIL
                )
        );

        verify(completionRepository, never()).save(any(EmploymentCompletion.class));
    }

    @Test
    void workerCannotConfirmAnotherWorkersApplication() {
        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));

        when(worker.getId()).thenReturn(WORKER_ID);
        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));

        when(applicationRepository.findByIdAndWorker_Id(
                APPLICATION_ID, WORKER_ID
        )).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> completionService.confirmCompletion(
                        new EmploymentCompletionRequest(APPLICATION_ID),
                        WORKER_EMAIL
                )
        );

        verify(completionRepository, never()).save(any(EmploymentCompletion.class));
    }

    @Test
    void missingUserCannotConfirmCompletion() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> completionService.confirmCompletion(
                        new EmploymentCompletionRequest(APPLICATION_ID),
                        FARMER_EMAIL
                )
        );

        verifyNoInteractions(applicationRepository, completionRepository);
    }

    @Test
    void adminCannotConfirmCompletion() {
        when(userRepository.findByEmail(ADMIN_EMAIL))
                .thenReturn(Optional.of(admin));

        when(admin.getRoles()).thenReturn(Set.of(Role.ADMIN));

        assertThrows(
                IllegalArgumentException.class,
                () -> completionService.confirmCompletion(
                        new EmploymentCompletionRequest(APPLICATION_ID),
                        ADMIN_EMAIL
                )
        );

        verifyNoInteractions(applicationRepository, completionRepository);
    }

    @Test
    void workerCanViewOwnCompletionHistory() {
        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));
        when(worker.getId()).thenReturn(WORKER_ID);

        stubResponseGraph();

        EmploymentCompletion completion = newCompletion();

        when(completionRepository.findByApplication_Worker_IdOrderByCreatedAtDesc(WORKER_ID))
                .thenReturn(List.of(completion));

        List<EmploymentCompletionResponse> responses =
                completionService.getMyCompletions(WORKER_EMAIL);

        assertEquals(1, responses.size());
        assertEquals(APPLICATION_ID, responses.get(0).applicationId());
        assertEquals(JOB_ID, responses.get(0).jobId());
        assertEquals("Wheat Harvesting", responses.get(0).jobTitle());

        verify(completionRepository)
                .findByApplication_Worker_IdOrderByCreatedAtDesc(WORKER_ID);
    }

    @Test
    void workerCanViewEmptyCompletionHistory() {
        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));
        when(worker.getId()).thenReturn(WORKER_ID);

        when(completionRepository.findByApplication_Worker_IdOrderByCreatedAtDesc(WORKER_ID))
                .thenReturn(List.of());

        List<EmploymentCompletionResponse> responses =
                completionService.getMyCompletions(WORKER_EMAIL);

        assertTrue(responses.isEmpty());
    }

    @Test
    void farmerCannotViewWorkerCompletionHistory() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles()).thenReturn(Set.of(Role.FARMER));

        assertThrows(
                IllegalArgumentException.class,
                () -> completionService.getMyCompletions(FARMER_EMAIL)
        );

        verifyNoInteractions(completionRepository);
    }

    @Test
    void farmerCanViewOwnJobCompletionHistory() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles()).thenReturn(Set.of(Role.FARMER));
        when(farmer.getId()).thenReturn(FARMER_ID);

        stubResponseGraph();

        EmploymentCompletion completion = newCompletion();

        when(completionRepository.findByApplication_Job_Farmer_IdOrderByCreatedAtDesc(FARMER_ID))
                .thenReturn(List.of(completion));

        List<EmploymentCompletionResponse> responses =
                completionService.getMyJobCompletions(FARMER_EMAIL);

        assertEquals(1, responses.size());
        assertEquals(APPLICATION_ID, responses.get(0).applicationId());
        assertEquals(FARMER_ID, responses.get(0).farmerId());

        verify(completionRepository)
                .findByApplication_Job_Farmer_IdOrderByCreatedAtDesc(FARMER_ID);
    }

    @Test
    void farmerCanViewEmptyJobCompletionHistory() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles()).thenReturn(Set.of(Role.FARMER));
        when(farmer.getId()).thenReturn(FARMER_ID);

        when(completionRepository.findByApplication_Job_Farmer_IdOrderByCreatedAtDesc(FARMER_ID))
                .thenReturn(List.of());

        List<EmploymentCompletionResponse> responses =
                completionService.getMyJobCompletions(FARMER_EMAIL);

        assertTrue(responses.isEmpty());
    }

    @Test
    void workerCannotViewFarmerJobCompletionHistory() {
        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));

        assertThrows(
                IllegalArgumentException.class,
                () -> completionService.getMyJobCompletions(WORKER_EMAIL)
        );

        verifyNoInteractions(completionRepository);
    }

    @Test
    void missingUserCannotViewWorkerHistory() {
        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> completionService.getMyCompletions(WORKER_EMAIL)
        );

        verifyNoInteractions(completionRepository);
    }

    @Test
    void missingUserCannotViewFarmerHistory() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> completionService.getMyJobCompletions(FARMER_EMAIL)
        );

        verifyNoInteractions(completionRepository);
    }
}
