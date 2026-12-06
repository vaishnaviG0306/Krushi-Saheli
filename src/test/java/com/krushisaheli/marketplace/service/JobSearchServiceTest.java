
package com.krushisaheli.marketplace.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.marketplace.dto.JobResponse;
import com.krushisaheli.marketplace.dto.JobSearchRequest;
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
import org.mockito.ArgumentCaptor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobSearchServiceTest {

    @Mock
    private JobRepository jobRepository;

    @InjectMocks
    private JobSearchService jobSearchService;

    private Job job;
    private User farmer;

    @BeforeEach
    void setUp() {
        job = mock(Job.class);
        farmer = mock(User.class);
    }

    private JobSearchRequest validRequest() {
        return new JobSearchRequest();
    }

    private void mockJobResponse() {
        when(job.getId()).thenReturn(10L);
        when(job.getFarmer()).thenReturn(farmer);
        when(farmer.getId()).thenReturn(1L);
        when(farmer.getFullName()).thenReturn("Test Farmer");

        when(job.getTitle()).thenReturn("Wheat Harvesting");
        when(job.getDescription()).thenReturn("Harvesting wheat");
        when(job.getCategory()).thenReturn(JobCategory.HARVESTING);
        when(job.getWagePerDay()).thenReturn(new BigDecimal("500.00"));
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

    private void mockSuccessfulSearch() {
        mockJobResponse();

        when(jobRepository.findAll(
                any(Specification.class),
                any(Pageable.class)
        )).thenAnswer(invocation -> {
            Pageable pageable = invocation.getArgument(1);

            return new PageImpl<>(
                    List.of(job),
                    pageable,
                    1
            );
        });
    }

    // DEFAULT SEARCH AND PAGINATION

    @Test
    void searchJobsSuccessfullyWithDefaultSettings() {
        mockSuccessfulSearch();

        Page<JobResponse> result =
                jobSearchService.searchJobs(validRequest());

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals("Wheat Harvesting",
                result.getContent().get(0).getTitle());

        ArgumentCaptor<Pageable> pageableCaptor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(jobRepository).findAll(
                any(Specification.class),
                pageableCaptor.capture()
        );

        Pageable pageable = pageableCaptor.getValue();

        assertEquals(0, pageable.getPageNumber());
        assertEquals(10, pageable.getPageSize());
        assertEquals(
                Sort.Direction.DESC,
                pageable.getSort().getOrderFor("createdAt").getDirection()
        );
    }

    // FILTER SEARCH

    @Test
    void searchJobsSuccessfullyWithFilters() {
        JobSearchRequest request = validRequest();

        request.setCategory(JobCategory.HARVESTING);
        request.setVillage("Akkalkot");
        request.setDistrict("Solapur");
        request.setState("Maharashtra");
        request.setPinCode("413216");
        request.setMinWage(new BigDecimal("300"));
        request.setMaxWage(new BigDecimal("800"));

        request.setPage(1);
        request.setSize(5);
        request.setSortBy("wagePerDay");
        request.setSortDirection("asc");

        mockSuccessfulSearch();

        Page<JobResponse> result =
                jobSearchService.searchJobs(request);

        assertNotNull(result);

        ArgumentCaptor<Pageable> pageableCaptor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(jobRepository).findAll(
                any(Specification.class),
                pageableCaptor.capture()
        );

        Pageable pageable = pageableCaptor.getValue();

        assertEquals(1, pageable.getPageNumber());
        assertEquals(5, pageable.getPageSize());
        assertEquals(
                Sort.Direction.ASC,
                pageable.getSort().getOrderFor("wagePerDay").getDirection()
        );
    }

    // WAGE VALIDATION

    @Test
    void searchJobsRejectsMinimumWageGreaterThanMaximumWage() {
        JobSearchRequest request = validRequest();

        request.setMinWage(new BigDecimal("1000"));
        request.setMaxWage(new BigDecimal("500"));

        assertThrows(IllegalArgumentException.class,
                () -> jobSearchService.searchJobs(request));

        verifyNoInteractions(jobRepository);
    }

    @Test
    void searchJobsRejectsNegativeMinimumWage() {
        JobSearchRequest request = validRequest();

        request.setMinWage(new BigDecimal("-100"));

        assertThrows(IllegalArgumentException.class,
                () -> jobSearchService.searchJobs(request));

        verifyNoInteractions(jobRepository);
    }

    @Test
    void searchJobsRejectsNegativeMaximumWage() {
        JobSearchRequest request = validRequest();

        request.setMaxWage(new BigDecimal("-100"));

        assertThrows(IllegalArgumentException.class,
                () -> jobSearchService.searchJobs(request));

        verifyNoInteractions(jobRepository);
    }

    // REQUEST VALIDATION

    @Test
    void searchJobsRejectsNullRequest() {
        assertThrows(IllegalArgumentException.class,
                () -> jobSearchService.searchJobs(null));

        verifyNoInteractions(jobRepository);
    }

    @Test
    void searchJobsRejectsNegativePageNumber() {
        JobSearchRequest request = validRequest();
        request.setPage(-1);

        assertThrows(IllegalArgumentException.class,
                () -> jobSearchService.searchJobs(request));

        verifyNoInteractions(jobRepository);
    }

    @Test
    void searchJobsRejectsInvalidPageSize() {
        JobSearchRequest request = validRequest();
        request.setSize(51);

        assertThrows(IllegalArgumentException.class,
                () -> jobSearchService.searchJobs(request));

        verifyNoInteractions(jobRepository);
    }

    // SORT VALIDATION

    @Test
    void searchJobsRejectsUnsupportedSortField() {
        JobSearchRequest request = validRequest();
        request.setSortBy("password");

        assertThrows(IllegalArgumentException.class,
                () -> jobSearchService.searchJobs(request));

        verifyNoInteractions(jobRepository);
    }

    @Test
    void searchJobsRejectsInvalidSortDirection() {
        JobSearchRequest request = validRequest();
        request.setSortDirection("sideways");

        assertThrows(IllegalArgumentException.class,
                () -> jobSearchService.searchJobs(request));

        verifyNoInteractions(jobRepository);
    }
}
