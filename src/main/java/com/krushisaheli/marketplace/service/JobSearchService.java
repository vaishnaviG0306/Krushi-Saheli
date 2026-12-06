
package com.krushisaheli.marketplace.service;

import com.krushisaheli.marketplace.dto.JobResponse;
import com.krushisaheli.marketplace.dto.JobSearchRequest;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;
import com.krushisaheli.marketplace.specification.JobSpecification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class JobSearchService {

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("createdAt", "wagePerDay", "startDate");

    private final JobRepository jobRepository;

    public JobSearchService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> searchJobs(JobSearchRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Search request cannot be empty"
            );
        }

        // Validate wage range
        if (request.getMinWage() != null
                && request.getMaxWage() != null
                && request.getMinWage()
                .compareTo(request.getMaxWage()) > 0) {

            throw new IllegalArgumentException(
                    "Minimum wage cannot exceed maximum wage"
            );
        }

        if ((request.getMinWage() != null
                && request.getMinWage().signum() < 0)
                || (request.getMaxWage() != null
                && request.getMaxWage().signum() < 0)) {

            throw new IllegalArgumentException(
                    "Wage cannot be negative"
            );
        }

        // Validate pagination
        int page = request.getPage() == null ? 0 : request.getPage();
        int size = request.getSize() == null ? 10 : request.getSize();

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 50) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 50"
            );
        }

        // Validate sorting field
        String sortBy = request.getSortBy() == null
                ? "createdAt"
                : request.getSortBy();

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sorting field"
            );
        }

        // Validate sorting direction
        String direction = request.getSortDirection() == null
                ? "desc"
                : request.getSortDirection();

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Sort direction must be asc or desc"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        // Apply all supported search filters
        Specification<Job> specification =
                JobSpecification.hasStatus(JobStatus.OPEN)
                        .and(JobSpecification.hasAvailableVacancies())
                        .and(JobSpecification.hasCategory(
                                request.getCategory()))
                        .and(JobSpecification.hasVillage(
                                request.getVillage()))
                        .and(JobSpecification.hasDistrict(
                                request.getDistrict()))
                        .and(JobSpecification.hasState(
                                request.getState()))
                        .and(JobSpecification.hasPinCode(
                                request.getPinCode()))
                        .and(JobSpecification.hasMinimumWage(
                                request.getMinWage()))
                        .and(JobSpecification.hasMaximumWage(
                                request.getMaxWage()));

        return jobRepository.findAll(specification, pageable)
                .map(this::mapToResponse);
    }

    private JobResponse mapToResponse(Job job) {

        return new JobResponse(
                job.getId(),
                job.getFarmer().getId(),
                job.getFarmer().getFullName(),
                job.getTitle(),
                job.getDescription(),
                job.getCategory(),
                job.getWagePerDay(),
                job.getStartDate(),
                job.getEndDate(),
                job.getRequiredWorkers(),
                job.getVacanciesFilled(),
                job.getVillage(),
                job.getDistrict(),
                job.getState(),
                job.getPinCode(),
                job.getStatus(),
                job.getCreatedAt()
        );
    }
}
