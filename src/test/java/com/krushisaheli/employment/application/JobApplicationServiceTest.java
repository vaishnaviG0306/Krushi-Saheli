
package com.krushisaheli.employment.application;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.ApplicationStatus;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    private JobApplicationRepository applicationRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JobApplicationService applicationService;

    private static final String WORKER_EMAIL = "worker@example.com";
    private static final String FARMER_EMAIL = "farmer@example.com";

    private static final Long WORKER_ID = 2L;
    private static final Long FARMER_ID = 1L;
    private static final Long JOB_ID = 10L;
    private static final Long APPLICATION_ID = 100L;

    private User worker;
    private User farmer;
    private Job job;

    @BeforeEach
    void setUp() {
        worker = mock(User.class);
        farmer = mock(User.class);
        job = mock(Job.class);
    }

    private void authenticateWorker() {
        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));
    }

    private void authenticateFarmer() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles()).thenReturn(Set.of(Role.FARMER));
    }

    private JobApplication createApplication(
            Job applicationJob,
            User applicationWorker,
            ApplicationStatus status) {

        JobApplication application = new JobApplication();
        application.setJob(applicationJob);
        application.setWorker(applicationWorker);
        application.setStatus(status);
        application.setCoverMessage("I am interested in this work.");

        return application;
    }

    private void mockApplicationResponse(
            Job applicationJob,
            User applicationWorker) {

        when(applicationJob.getId()).thenReturn(JOB_ID);
        when(applicationJob.getTitle()).thenReturn("Wheat Harvesting");

        when(applicationWorker.getId()).thenReturn(WORKER_ID);
        when(applicationWorker.getFullName()).thenReturn("Test Worker");
    }

    // --------------------------------------------------
    // WORKER APPLICATION TESTS
    // --------------------------------------------------

    @Test
    void applyForJobSuccessfully() {
        authenticateWorker();

        when(worker.getId()).thenReturn(WORKER_ID);

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getStatus()).thenReturn(JobStatus.OPEN);
        when(job.getStartDate()).thenReturn(LocalDate.now().plusDays(2));
        when(job.getVacanciesFilled()).thenReturn(0);
        when(job.getRequiredWorkers()).thenReturn(5);
        when(job.getFarmer()).thenReturn(farmer);
        when(farmer.getId()).thenReturn(FARMER_ID);

        when(applicationRepository.existsByJob_IdAndWorker_Id(
                JOB_ID, WORKER_ID)).thenReturn(false);

        mockApplicationResponse(job, worker);

        when(applicationRepository.save(any(JobApplication.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ApplyJobRequest request =
                new ApplyJobRequest("I have experience in harvesting.");

        ApplicationResponse response = applicationService.applyForJob(
                JOB_ID, WORKER_EMAIL, request
        );

        assertNotNull(response);
        assertEquals(JOB_ID, response.jobId());
        assertEquals(WORKER_ID, response.workerId());
        assertEquals("Wheat Harvesting", response.jobTitle());
        assertEquals(ApplicationStatus.PENDING, response.status());
        assertEquals(
                "I have experience in harvesting.",
                response.coverMessage()
        );

        verify(applicationRepository).save(any(JobApplication.class));
    }

    @Test
    void applyForJobRejectsUnknownWorker() {
        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.applyForJob(
                        JOB_ID,
                        WORKER_EMAIL,
                        new ApplyJobRequest("Interested")
                ));

        verifyNoInteractions(jobRepository);
        verifyNoInteractions(applicationRepository);
    }

    @Test
    void applyForJobRejectsNonWorker() {
        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.FARMER));

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.applyForJob(
                        JOB_ID,
                        WORKER_EMAIL,
                        new ApplyJobRequest("Interested")
                ));

        verifyNoInteractions(jobRepository);
    }

    @Test
    void applyForJobRejectsMissingJob() {
        authenticateWorker();

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.applyForJob(
                        JOB_ID,
                        WORKER_EMAIL,
                        new ApplyJobRequest("Interested")
                ));

        verifyNoInteractions(applicationRepository);
    }

    @Test
    void applyForJobRejectsNonOpenJob() {
        authenticateWorker();

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getStatus()).thenReturn(JobStatus.CLOSED);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.applyForJob(
                        JOB_ID,
                        WORKER_EMAIL,
                        new ApplyJobRequest("Interested")
                ));

        verifyNoInteractions(applicationRepository);
    }

    @Test
    void applyForJobRejectsJobThatHasAlreadyStarted() {
        authenticateWorker();

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getStatus()).thenReturn(JobStatus.OPEN);
        when(job.getStartDate()).thenReturn(LocalDate.now().minusDays(1));

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.applyForJob(
                        JOB_ID,
                        WORKER_EMAIL,
                        new ApplyJobRequest("Interested")
                ));

        verifyNoInteractions(applicationRepository);
    }

    @Test
    void applyForJobRejectsWhenNoVacanciesAreAvailable() {
        authenticateWorker();

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getStatus()).thenReturn(JobStatus.OPEN);
        when(job.getStartDate()).thenReturn(LocalDate.now().plusDays(2));
        when(job.getVacanciesFilled()).thenReturn(5);
        when(job.getRequiredWorkers()).thenReturn(5);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.applyForJob(
                        JOB_ID,
                        WORKER_EMAIL,
                        new ApplyJobRequest("Interested")
                ));

        verifyNoInteractions(applicationRepository);
    }

    @Test
    void applyForJobRejectsFarmersOwnJob() {
        authenticateWorker();

        when(worker.getId()).thenReturn(FARMER_ID);

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getStatus()).thenReturn(JobStatus.OPEN);
        when(job.getStartDate()).thenReturn(LocalDate.now().plusDays(2));
        when(job.getVacanciesFilled()).thenReturn(0);
        when(job.getRequiredWorkers()).thenReturn(5);
        when(job.getFarmer()).thenReturn(farmer);
        when(farmer.getId()).thenReturn(FARMER_ID);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.applyForJob(
                        JOB_ID,
                        WORKER_EMAIL,
                        new ApplyJobRequest("Interested")
                ));

        verifyNoInteractions(applicationRepository);
    }

    @Test
    void applyForJobRejectsDuplicateApplication() {
        authenticateWorker();

        when(worker.getId()).thenReturn(WORKER_ID);

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getStatus()).thenReturn(JobStatus.OPEN);
        when(job.getStartDate()).thenReturn(LocalDate.now().plusDays(2));
        when(job.getVacanciesFilled()).thenReturn(0);
        when(job.getRequiredWorkers()).thenReturn(5);
        when(job.getFarmer()).thenReturn(farmer);
        when(farmer.getId()).thenReturn(FARMER_ID);

        when(applicationRepository.existsByJob_IdAndWorker_Id(
                JOB_ID, WORKER_ID)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.applyForJob(
                        JOB_ID,
                        WORKER_EMAIL,
                        new ApplyJobRequest("Interested")
                ));

        verify(applicationRepository, never()).save(any());
    }

    // --------------------------------------------------
    // WORKER APPLICATION MANAGEMENT TESTS
    // --------------------------------------------------

    @Test
    void getMyApplicationsSuccessfully() {
        authenticateWorker();

        when(worker.getId()).thenReturn(WORKER_ID);

        JobApplication application = createApplication(
                job, worker, ApplicationStatus.PENDING
        );

        mockApplicationResponse(job, worker);

        when(applicationRepository.findByWorker_IdOrderByAppliedAtDesc(
                WORKER_ID)).thenReturn(List.of(application));

        List<ApplicationResponse> responses =
                applicationService.getMyApplications(WORKER_EMAIL);

        assertEquals(1, responses.size());
        assertEquals(JOB_ID, responses.get(0).jobId());
        assertEquals(ApplicationStatus.PENDING, responses.get(0).status());
    }

    @Test
    void withdrawApplicationSuccessfully() {
        authenticateWorker();

        when(worker.getId()).thenReturn(WORKER_ID);

        JobApplication application = createApplication(
                job, worker, ApplicationStatus.PENDING
        );

        mockApplicationResponse(job, worker);

        when(applicationRepository.findByIdAndWorker_Id(
                APPLICATION_ID, WORKER_ID))
                .thenReturn(Optional.of(application));

        ApplicationResponse response =
                applicationService.withdrawApplication(
                        APPLICATION_ID, WORKER_EMAIL
                );

        assertEquals(ApplicationStatus.WITHDRAWN, response.status());
        assertEquals(
                ApplicationStatus.WITHDRAWN,
                application.getStatus()
        );
    }

    @Test
    void withdrawApplicationRejectsMissingApplication() {
        authenticateWorker();

        when(worker.getId()).thenReturn(WORKER_ID);

        when(applicationRepository.findByIdAndWorker_Id(
                APPLICATION_ID, WORKER_ID))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.withdrawApplication(
                        APPLICATION_ID, WORKER_EMAIL
                ));
    }

    @Test
    void withdrawApplicationRejectsNonPendingApplication() {
        authenticateWorker();

        when(worker.getId()).thenReturn(WORKER_ID);

        JobApplication application = createApplication(
                job, worker, ApplicationStatus.ACCEPTED
        );

        when(applicationRepository.findByIdAndWorker_Id(
                APPLICATION_ID, WORKER_ID))
                .thenReturn(Optional.of(application));

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.withdrawApplication(
                        APPLICATION_ID, WORKER_EMAIL
                ));

        assertEquals(ApplicationStatus.ACCEPTED, application.getStatus());
    }

    // --------------------------------------------------
    // FARMER APPLICANT VIEW TESTS
    // --------------------------------------------------

    @Test
    void getApplicantsForJobSuccessfully() {
        authenticateFarmer();

        when(farmer.getId()).thenReturn(FARMER_ID);

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getFarmer()).thenReturn(farmer);

        JobApplication application = createApplication(
                job, worker, ApplicationStatus.PENDING
        );

        mockApplicationResponse(job, worker);

        when(applicationRepository.findByJob_IdOrderByAppliedAtDesc(
                JOB_ID)).thenReturn(List.of(application));

        List<ApplicationResponse> responses =
                applicationService.getApplicantsForJob(
                        JOB_ID, FARMER_EMAIL
                );

        assertEquals(1, responses.size());
        assertEquals(WORKER_ID, responses.get(0).workerId());
    }

    @Test
    void getApplicantsForJobRejectsNonFarmer() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles()).thenReturn(Set.of(Role.WORKER));

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.getApplicantsForJob(
                        JOB_ID, FARMER_EMAIL
                ));

        verifyNoInteractions(jobRepository);
    }

    @Test
    void getApplicantsForJobRejectsAnotherFarmersJob() {
        authenticateFarmer();

        User anotherFarmer = mock(User.class);

        when(farmer.getId()).thenReturn(FARMER_ID);

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getFarmer()).thenReturn(anotherFarmer);
        when(anotherFarmer.getId()).thenReturn(99L);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.getApplicantsForJob(
                        JOB_ID, FARMER_EMAIL
                ));

        verifyNoInteractions(applicationRepository);
    }

    // --------------------------------------------------
    // ACCEPT APPLICATION TESTS
    // --------------------------------------------------

    @Test
    void acceptApplicationSuccessfully() {
        authenticateFarmer();

        when(farmer.getId()).thenReturn(FARMER_ID);

        when(jobRepository.findByIdForUpdate(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getFarmer()).thenReturn(farmer);
        when(job.getStatus()).thenReturn(JobStatus.OPEN);
        when(job.getVacanciesFilled()).thenReturn(0);
        when(job.getRequiredWorkers()).thenReturn(5);

        JobApplication application = createApplication(
                job, worker, ApplicationStatus.PENDING
        );

        mockApplicationResponse(job, worker);

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID, FARMER_ID))
                .thenReturn(Optional.of(application));

        ApplicationResponse response =
                applicationService.acceptApplication(
                        JOB_ID, APPLICATION_ID, FARMER_EMAIL
                );

        assertEquals(ApplicationStatus.ACCEPTED, response.status());
        assertEquals(ApplicationStatus.ACCEPTED, application.getStatus());

        verify(job).setVacanciesFilled(1);
        verify(job, never()).setStatus(JobStatus.FILLED);
    }

    @Test
    void acceptApplicationMarksJobFilledWhenLastVacancyIsTaken() {
        authenticateFarmer();

        when(farmer.getId()).thenReturn(FARMER_ID);

        when(jobRepository.findByIdForUpdate(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getId()).thenReturn(JOB_ID);
        when(job.getFarmer()).thenReturn(farmer);
        when(job.getStatus()).thenReturn(JobStatus.OPEN);

        when(job.getVacanciesFilled()).thenReturn(1, 1, 2);
        when(job.getRequiredWorkers()).thenReturn(2);

        JobApplication application = createApplication(
                job, worker, ApplicationStatus.PENDING
        );

        mockApplicationResponse(job, worker);

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID, FARMER_ID))
                .thenReturn(Optional.of(application));

        applicationService.acceptApplication(
                JOB_ID, APPLICATION_ID, FARMER_EMAIL
        );

        assertEquals(ApplicationStatus.ACCEPTED, application.getStatus());

        verify(job).setVacanciesFilled(2);
        verify(job).setStatus(JobStatus.FILLED);
    }

    @Test
    void acceptApplicationRejectsNonOpenJob() {
        authenticateFarmer();

        when(farmer.getId()).thenReturn(FARMER_ID);

        when(jobRepository.findByIdForUpdate(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getFarmer()).thenReturn(farmer);
        when(job.getStatus()).thenReturn(JobStatus.CLOSED);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.acceptApplication(
                        JOB_ID, APPLICATION_ID, FARMER_EMAIL
                ));

        verifyNoInteractions(applicationRepository);
    }

    @Test
    void acceptApplicationRejectsNonPendingApplication() {
        authenticateFarmer();

        when(farmer.getId()).thenReturn(FARMER_ID);

        when(jobRepository.findByIdForUpdate(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getFarmer()).thenReturn(farmer);
        when(job.getStatus()).thenReturn(JobStatus.OPEN);

        JobApplication application = createApplication(
                job, worker, ApplicationStatus.REJECTED
        );

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID, FARMER_ID))
                .thenReturn(Optional.of(application));

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.acceptApplication(
                        JOB_ID, APPLICATION_ID, FARMER_EMAIL
                ));

        verify(job, never()).setVacanciesFilled(anyInt());
    }

    @Test
    void acceptApplicationRejectsWhenNoVacanciesRemain() {
        authenticateFarmer();

        when(farmer.getId()).thenReturn(FARMER_ID);

        when(jobRepository.findByIdForUpdate(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getId()).thenReturn(JOB_ID);
        when(job.getFarmer()).thenReturn(farmer);
        when(job.getStatus()).thenReturn(JobStatus.OPEN);
        when(job.getVacanciesFilled()).thenReturn(5);
        when(job.getRequiredWorkers()).thenReturn(5);

        JobApplication application = createApplication(
                job, worker, ApplicationStatus.PENDING
        );

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID, FARMER_ID))
                .thenReturn(Optional.of(application));

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.acceptApplication(
                        JOB_ID, APPLICATION_ID, FARMER_EMAIL
                ));

        assertEquals(ApplicationStatus.PENDING, application.getStatus());

        verify(job, never()).setVacanciesFilled(anyInt());
        verify(job, never()).setStatus(JobStatus.FILLED);
    }

    // --------------------------------------------------
    // REJECT APPLICATION TESTS
    // --------------------------------------------------

    @Test
    void rejectApplicationSuccessfully() {
        authenticateFarmer();

        when(farmer.getId()).thenReturn(FARMER_ID);

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getFarmer()).thenReturn(farmer);

        JobApplication application = createApplication(
                job, worker, ApplicationStatus.PENDING
        );

        mockApplicationResponse(job, worker);

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID, FARMER_ID))
                .thenReturn(Optional.of(application));

        ApplicationResponse response =
                applicationService.rejectApplication(
                        JOB_ID, APPLICATION_ID, FARMER_EMAIL
                );

        assertEquals(ApplicationStatus.REJECTED, response.status());
        assertEquals(ApplicationStatus.REJECTED, application.getStatus());
    }

    @Test
    void rejectApplicationRejectsNonPendingApplication() {
        authenticateFarmer();

        when(farmer.getId()).thenReturn(FARMER_ID);

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getFarmer()).thenReturn(farmer);

        JobApplication application = createApplication(
                job, worker, ApplicationStatus.ACCEPTED
        );

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID, FARMER_ID))
                .thenReturn(Optional.of(application));

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.rejectApplication(
                        JOB_ID, APPLICATION_ID, FARMER_EMAIL
                ));

        assertEquals(ApplicationStatus.ACCEPTED, application.getStatus());
    }
}
