
package com.krushisaheli.admin.service;

import com.krushisaheli.admin.dto.AdminDashboardResponse;
import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private JobApplicationRepository jobApplicationRepository;

    @InjectMocks
    private AdminDashboardService adminDashboardService;

    @Test
    void getDashboardStatisticsShouldCalculateAllStatisticsCorrectly() {

        User farmer = mock(User.class);
        when(farmer.getRoles()).thenReturn(Set.of(Role.FARMER));
        when(farmer.isEnabled()).thenReturn(true);

        User worker = mock(User.class);
        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));
        when(worker.isEnabled()).thenReturn(true);

        User inactiveFarmer = mock(User.class);
        when(inactiveFarmer.getRoles()).thenReturn(Set.of(Role.FARMER));
        when(inactiveFarmer.isEnabled()).thenReturn(false);

        User farmerAndWorker = mock(User.class);
        when(farmerAndWorker.getRoles())
                .thenReturn(Set.of(Role.FARMER, Role.WORKER));
        when(farmerAndWorker.isEnabled()).thenReturn(true);

        when(userRepository.findAll()).thenReturn(
                List.of(farmer, worker, inactiveFarmer, farmerAndWorker)
        );

        when(jobRepository.count()).thenReturn(10L);

        when(jobRepository.findByStatus(JobStatus.OPEN))
                .thenReturn(List.of(mock(Job.class), mock(Job.class)));

        when(jobRepository.findByStatus(JobStatus.FILLED))
                .thenReturn(List.of(
                        mock(Job.class),
                        mock(Job.class),
                        mock(Job.class)
                ));

        when(jobRepository.findByStatus(JobStatus.CLOSED))
                .thenReturn(List.of(mock(Job.class)));

        when(jobRepository.findByStatus(JobStatus.CANCELLED))
                .thenReturn(List.of(mock(Job.class), mock(Job.class)));

        when(jobApplicationRepository.count()).thenReturn(15L);

        AdminDashboardResponse response =
                adminDashboardService.getDashboardStatistics();

        assertEquals(4L, response.totalUsers());
        assertEquals(3L, response.totalFarmers());
        assertEquals(2L, response.totalWorkers());
        assertEquals(3L, response.activeUsers());
        assertEquals(1L, response.inactiveUsers());

        assertEquals(10L, response.totalJobs());
        assertEquals(2L, response.openJobs());
        assertEquals(3L, response.filledJobs());
        assertEquals(1L, response.closedJobs());
        assertEquals(2L, response.cancelledJobs());

        assertEquals(15L, response.totalApplications());

        verify(userRepository).findAll();
        verify(jobRepository).count();
        verify(jobRepository).findByStatus(JobStatus.OPEN);
        verify(jobRepository).findByStatus(JobStatus.FILLED);
        verify(jobRepository).findByStatus(JobStatus.CLOSED);
        verify(jobRepository).findByStatus(JobStatus.CANCELLED);
        verify(jobApplicationRepository).count();
    }

    @Test
    void getDashboardStatisticsShouldReturnZeroForEmptyDatabase() {

        when(userRepository.findAll()).thenReturn(List.of());
        when(jobRepository.count()).thenReturn(0L);

        when(jobRepository.findByStatus(JobStatus.OPEN)).thenReturn(List.of());
        when(jobRepository.findByStatus(JobStatus.FILLED)).thenReturn(List.of());
        when(jobRepository.findByStatus(JobStatus.CLOSED)).thenReturn(List.of());
        when(jobRepository.findByStatus(JobStatus.CANCELLED)).thenReturn(List.of());

        when(jobApplicationRepository.count()).thenReturn(0L);

        AdminDashboardResponse response =
                adminDashboardService.getDashboardStatistics();

        assertEquals(0L, response.totalUsers());
        assertEquals(0L, response.totalFarmers());
        assertEquals(0L, response.totalWorkers());
        assertEquals(0L, response.activeUsers());
        assertEquals(0L, response.inactiveUsers());

        assertEquals(0L, response.totalJobs());
        assertEquals(0L, response.openJobs());
        assertEquals(0L, response.filledJobs());
        assertEquals(0L, response.closedJobs());
        assertEquals(0L, response.cancelledJobs());

        assertEquals(0L, response.totalApplications());
    }

    @Test
    void getDashboardStatisticsShouldCountUsersWithMultipleRolesInBothCategories() {

        User farmerAndWorker = mock(User.class);

        when(farmerAndWorker.getRoles())
                .thenReturn(Set.of(Role.FARMER, Role.WORKER));

        when(farmerAndWorker.isEnabled()).thenReturn(true);

        when(userRepository.findAll()).thenReturn(List.of(farmerAndWorker));

        when(jobRepository.count()).thenReturn(0L);

        when(jobRepository.findByStatus(any(JobStatus.class)))
                .thenReturn(List.of());

        when(jobApplicationRepository.count()).thenReturn(0L);

        AdminDashboardResponse response =
                adminDashboardService.getDashboardStatistics();

        assertEquals(1L, response.totalUsers());
        assertEquals(1L, response.totalFarmers());
        assertEquals(1L, response.totalWorkers());
        assertEquals(1L, response.activeUsers());
        assertEquals(0L, response.inactiveUsers());
    }
}
