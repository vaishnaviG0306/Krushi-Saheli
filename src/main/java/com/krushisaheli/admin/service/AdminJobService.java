
package com.krushisaheli.admin.service;

import com.krushisaheli.marketplace.dto.JobResponse;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminJobService {

    private final JobRepository jobRepository;
    private final AdminActivityLogService activityLogService;

    public AdminJobService(
            JobRepository jobRepository,
            AdminActivityLogService activityLogService) {

        this.jobRepository = jobRepository;
        this.activityLogService = activityLogService;
    }

    // View all jobs posted on the platform
    @Transactional(readOnly = true)
    public List<JobResponse> getAllJobs() {

        return jobRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // View jobs by status
    @Transactional(readOnly = true)
    public List<JobResponse> getJobsByStatus(JobStatus status) {

        return jobRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // View a particular job
    @Transactional(readOnly = true)
    public JobResponse getJobById(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found"));

        return mapToResponse(job);
    }

    // Moderate job by changing its status
    @Transactional
    public JobResponse updateJobStatus(Long jobId, JobStatus status) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found"));

        if (status == null) {
            throw new IllegalArgumentException("Job status is required");
        }

        if (job.getStatus() == JobStatus.FILLED
                && status != JobStatus.FILLED) {
            throw new IllegalArgumentException(
                    "A filled job cannot be reopened through moderation");
        }

        if (job.getStatus() == JobStatus.CANCELLED
                && status != JobStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "A cancelled job cannot be reopened through moderation");
        }

        if (status == JobStatus.FILLED
                && job.getVacanciesFilled() < job.getRequiredWorkers()) {
            throw new IllegalArgumentException(
                    "Job cannot be marked FILLED until all vacancies are filled");
        }

        if (status == JobStatus.OPEN
                && job.getVacanciesFilled() >= job.getRequiredWorkers()) {
            throw new IllegalArgumentException(
                    "Job cannot be opened because all vacancies are filled");
        }

        JobStatus previousStatus = job.getStatus();

        if (previousStatus != status) {

            job.setStatus(status);

            Job updatedJob = jobRepository.save(job);

            activityLogService.logActivity(
                    "JOB_STATUS_CHANGED",
                    "JOB",
                    job.getId(),
                    "Changed job '" + job.getTitle()
                            + "' status from " + previousStatus
                            + " to " + status
            );

            return mapToResponse(updatedJob);
        }

        return mapToResponse(job);
    }

    // Convert Job entity into response DTO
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
