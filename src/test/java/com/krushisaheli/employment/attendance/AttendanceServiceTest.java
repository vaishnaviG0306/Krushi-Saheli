
package com.krushisaheli.employment.attendance;

import com.krushisaheli.employment.application.JobApplication;
import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.ApplicationStatus;
import com.krushisaheli.marketplace.repository.JobRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JobApplicationRepository applicationRepository;

    @InjectMocks
    private AttendanceService attendanceService;

    private static final String FARMER_EMAIL = "farmer@test.com";
    private static final String WORKER_EMAIL = "worker@test.com";

    private static final Long FARMER_ID = 1L;
    private static final Long WORKER_ID = 2L;
    private static final Long JOB_ID = 10L;

    private User farmer;
    private User worker;
    private Job job;

    @BeforeEach
    void setUp() {
        farmer = mock(User.class);
        worker = mock(User.class);
        job = mock(Job.class);
    }

    // --------------------------------------------------
    // TEST HELPERS
    // --------------------------------------------------

    private void authenticateFarmer() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles()).thenReturn(Set.of(Role.FARMER));
    }

    private void authenticateWorker() {
        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));
    }

    private void stubOwnedJob() {
        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getFarmer()).thenReturn(farmer);
        when(farmer.getId()).thenReturn(FARMER_ID);
    }

    private void stubJobDates(LocalDate start, LocalDate end) {
        when(job.getStartDate()).thenReturn(start);
        when(job.getEndDate()).thenReturn(end);
    }

    private void stubAcceptedApplication() {
        when(applicationRepository
                .findByJob_IdAndWorker_IdAndStatus(
                        JOB_ID,
                        WORKER_ID,
                        ApplicationStatus.ACCEPTED
                ))
                .thenReturn(Optional.of(mock(JobApplication.class)));
    }

    private void stubWorkerIdentity() {
        when(worker.getId()).thenReturn(WORKER_ID);
        when(worker.getFullName()).thenReturn("Test Worker");
    }

    private MarkAttendanceRequest validRequest() {
        return new MarkAttendanceRequest(
                WORKER_ID,
                LocalDate.now().minusDays(1),
                AttendanceStatus.PRESENT,
                "Work completed"
        );
    }

    private Attendance mockAttendance() {
        Attendance attendance = mock(Attendance.class);

        Job attendanceJob = mock(Job.class);
        User attendanceWorker = mock(User.class);

        when(attendance.getId()).thenReturn(100L);

        when(attendance.getJob()).thenReturn(attendanceJob);
        when(attendanceJob.getId()).thenReturn(JOB_ID);
        when(attendanceJob.getTitle()).thenReturn("Wheat Harvesting");

        when(attendance.getWorker()).thenReturn(attendanceWorker);
        when(attendanceWorker.getId()).thenReturn(WORKER_ID);
        when(attendanceWorker.getFullName()).thenReturn("Test Worker");

        when(attendance.getStatus()).thenReturn(AttendanceStatus.PRESENT);
        when(attendance.getAttendanceDate())
                .thenReturn(LocalDate.now().minusDays(1));
        when(attendance.getRemarks()).thenReturn("Completed");

        return attendance;
    }

    // --------------------------------------------------
    // MARK ATTENDANCE
    // --------------------------------------------------

    @Test
    void markAttendanceSuccessfully() {

        authenticateFarmer();
        stubOwnedJob();

        when(job.getId()).thenReturn(JOB_ID);
        when(job.getTitle()).thenReturn("Wheat Harvesting");

        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));
        stubWorkerIdentity();

        stubAcceptedApplication();

        stubJobDates(
                LocalDate.now().minusDays(5),
                LocalDate.now().plusDays(5)
        );

        when(attendanceRepository
                .existsByJob_IdAndWorker_IdAndAttendanceDate(
                        JOB_ID,
                        WORKER_ID,
                        LocalDate.now().minusDays(1)
                ))
                .thenReturn(false);

        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> {
                    Attendance saved = invocation.getArgument(0);
                    saved.setId(100L);
                    return saved;
                });

        AttendanceResponse response = attendanceService.markAttendance(
                JOB_ID,
                FARMER_EMAIL,
                validRequest()
        );

        assertNotNull(response);
        assertEquals(100L, response.attendanceId());
        assertEquals(JOB_ID, response.jobId());
        assertEquals("Wheat Harvesting", response.jobTitle());
        assertEquals(WORKER_ID, response.workerId());
        assertEquals("Test Worker", response.workerName());
        assertEquals(AttendanceStatus.PRESENT, response.status());
        assertEquals("Work completed", response.remarks());

        ArgumentCaptor<Attendance> captor =
                ArgumentCaptor.forClass(Attendance.class);

        verify(attendanceRepository).save(captor.capture());

        Attendance saved = captor.getValue();

        assertSame(job, saved.getJob());
        assertSame(worker, saved.getWorker());
        assertEquals(AttendanceStatus.PRESENT, saved.getStatus());
        assertEquals(
                LocalDate.now().minusDays(1),
                saved.getAttendanceDate()
        );
        assertEquals("Work completed", saved.getRemarks());
    }

    @Test
    void markAttendanceRejectsUnknownFarmer() {

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        JOB_ID, FARMER_EMAIL, validRequest()
                )
        );

        verifyNoInteractions(jobRepository);
    }

    @Test
    void markAttendanceRejectsUserWithoutFarmerRole() {

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles()).thenReturn(Set.of(Role.WORKER));

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        JOB_ID, FARMER_EMAIL, validRequest()
                )
        );

        verifyNoInteractions(jobRepository);
    }

    @Test
    void markAttendanceRejectsNonexistentJob() {

        authenticateFarmer();

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        JOB_ID, FARMER_EMAIL, validRequest()
                )
        );
    }

    @Test
    void farmerCannotMarkAttendanceForAnotherFarmersJob() {

        authenticateFarmer();

        when(farmer.getId()).thenReturn(FARMER_ID);

        User anotherFarmer = mock(User.class);

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getFarmer()).thenReturn(anotherFarmer);
        when(anotherFarmer.getId()).thenReturn(99L);

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        JOB_ID, FARMER_EMAIL, validRequest()
                )
        );

        verifyNoInteractions(attendanceRepository, applicationRepository);
        verify(userRepository, never()).findById(any());
    }

    @Test
    void markAttendanceRejectsNonexistentWorker() {

        authenticateFarmer();
        stubOwnedJob();

        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        JOB_ID, FARMER_EMAIL, validRequest()
                )
        );
    }

    @Test
    void markAttendanceRejectsUserWithoutWorkerRole() {

        authenticateFarmer();
        stubOwnedJob();

        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.FARMER));

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        JOB_ID, FARMER_EMAIL, validRequest()
                )
        );

        verifyNoInteractions(applicationRepository, attendanceRepository);
    }

    @Test
    void markAttendanceRejectsWorkerWithoutAcceptedApplication() {

        authenticateFarmer();
        stubOwnedJob();

        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));
        when(worker.getId()).thenReturn(WORKER_ID);

        when(applicationRepository
                .findByJob_IdAndWorker_IdAndStatus(
                        JOB_ID,
                        WORKER_ID,
                        ApplicationStatus.ACCEPTED
                ))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        JOB_ID, FARMER_EMAIL, validRequest()
                )
        );

        verifyNoInteractions(attendanceRepository);
    }

    @Test
    void markAttendanceRejectsFutureDate() {

        authenticateFarmer();
        stubOwnedJob();

        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));
        when(worker.getId()).thenReturn(WORKER_ID);

        stubAcceptedApplication();

        MarkAttendanceRequest request = new MarkAttendanceRequest(
                WORKER_ID,
                LocalDate.now().plusDays(1),
                AttendanceStatus.PRESENT,
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        JOB_ID, FARMER_EMAIL, request
                )
        );

        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void markAttendanceRejectsDateBeforeJobStart() {

        authenticateFarmer();
        stubOwnedJob();

        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));
        when(worker.getId()).thenReturn(WORKER_ID);

        stubAcceptedApplication();

        when(job.getStartDate())
                .thenReturn(LocalDate.now().minusDays(2));

        MarkAttendanceRequest request = new MarkAttendanceRequest(
                WORKER_ID,
                LocalDate.now().minusDays(3),
                AttendanceStatus.PRESENT,
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        JOB_ID, FARMER_EMAIL, request
                )
        );

        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void markAttendanceRejectsDateAfterJobEnd() {

        authenticateFarmer();
        stubOwnedJob();

        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));
        when(worker.getId()).thenReturn(WORKER_ID);

        stubAcceptedApplication();

        stubJobDates(
                LocalDate.now().minusDays(5),
                LocalDate.now().minusDays(2)
        );

        MarkAttendanceRequest request = new MarkAttendanceRequest(
                WORKER_ID,
                LocalDate.now().minusDays(1),
                AttendanceStatus.PRESENT,
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        JOB_ID, FARMER_EMAIL, request
                )
        );

        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void markAttendanceRejectsDuplicateRecord() {

        authenticateFarmer();
        stubOwnedJob();

        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));
        when(worker.getId()).thenReturn(WORKER_ID);

        stubAcceptedApplication();

        stubJobDates(
                LocalDate.now().minusDays(5),
                LocalDate.now().plusDays(5)
        );

        when(attendanceRepository
                .existsByJob_IdAndWorker_IdAndAttendanceDate(
                        JOB_ID,
                        WORKER_ID,
                        LocalDate.now().minusDays(1)
                ))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        JOB_ID, FARMER_EMAIL, validRequest()
                )
        );

        verify(attendanceRepository, never()).save(any());
    }

    // --------------------------------------------------
    // WORKER ATTENDANCE HISTORY
    // --------------------------------------------------

    @Test
    void getMyAttendanceSuccessfully() {

        authenticateWorker();
        when(worker.getId()).thenReturn(WORKER_ID);

        Attendance attendance = mockAttendance();

        when(attendanceRepository
                .findByWorker_IdOrderByAttendanceDateDesc(WORKER_ID))
                .thenReturn(List.of(attendance));

        List<AttendanceResponse> responses =
                attendanceService.getMyAttendance(WORKER_EMAIL);

        assertEquals(1, responses.size());
        assertEquals(100L, responses.get(0).attendanceId());
        assertEquals(JOB_ID, responses.get(0).jobId());
        assertEquals("Wheat Harvesting", responses.get(0).jobTitle());
        assertEquals(WORKER_ID, responses.get(0).workerId());
        assertEquals("Test Worker", responses.get(0).workerName());
        assertEquals(AttendanceStatus.PRESENT, responses.get(0).status());
    }

    @Test
    void getMyAttendanceReturnsEmptyListWhenNoRecordsExist() {

        authenticateWorker();
        when(worker.getId()).thenReturn(WORKER_ID);

        when(attendanceRepository
                .findByWorker_IdOrderByAttendanceDateDesc(WORKER_ID))
                .thenReturn(List.of());

        List<AttendanceResponse> responses =
                attendanceService.getMyAttendance(WORKER_EMAIL);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void farmerCannotAccessWorkerAttendanceHistory() {

        authenticateFarmer();

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.getMyAttendance(FARMER_EMAIL)
        );

        verifyNoInteractions(attendanceRepository);
    }

    // --------------------------------------------------
    // FARMER JOB ATTENDANCE
    // --------------------------------------------------

    @Test
    void getJobAttendanceSuccessfully() {

        authenticateFarmer();
        stubOwnedJob();

        Attendance attendance = mockAttendance();

        when(attendanceRepository
                .findByJob_IdOrderByAttendanceDateDesc(JOB_ID))
                .thenReturn(List.of(attendance));

        List<AttendanceResponse> responses =
                attendanceService.getJobAttendance(
                        JOB_ID, FARMER_EMAIL
                );

        assertEquals(1, responses.size());
        assertEquals(JOB_ID, responses.get(0).jobId());
        assertEquals("Wheat Harvesting", responses.get(0).jobTitle());
        assertEquals(WORKER_ID, responses.get(0).workerId());
        assertEquals("Test Worker", responses.get(0).workerName());
    }

    @Test
    void farmerCannotViewAnotherFarmersJobAttendance() {

        authenticateFarmer();
        when(farmer.getId()).thenReturn(FARMER_ID);

        User anotherFarmer = mock(User.class);

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.of(job));

        when(job.getFarmer()).thenReturn(anotherFarmer);
        when(anotherFarmer.getId()).thenReturn(99L);

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.getJobAttendance(
                        JOB_ID, FARMER_EMAIL
                )
        );

        verifyNoInteractions(attendanceRepository);
    }

    @Test
    void getJobAttendanceRejectsNonexistentJob() {

        authenticateFarmer();

        when(jobRepository.findById(JOB_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.getJobAttendance(
                        JOB_ID, FARMER_EMAIL
                )
        );

        verifyNoInteractions(attendanceRepository);
    }

    @Test
    void workerCannotViewFarmersJobAttendance() {

        authenticateWorker();

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.getJobAttendance(
                        JOB_ID, WORKER_EMAIL
                )
        );

        verifyNoInteractions(jobRepository, attendanceRepository);
    }
}
