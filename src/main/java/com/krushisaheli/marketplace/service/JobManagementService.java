
package com.krushisaheli.marketplace.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.dto.JobResponse;
import com.krushisaheli.marketplace.dto.UpdateJobRequest;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class JobManagementService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public JobManagementService(
            JobRepository jobRepository,
            UserRepository userRepository) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public JobResponse updateJob(
            Long jobId,
            String email,
            UpdateJobRequest request) {

        User farmer = getFarmer(email);
        Job job = getOwnedJob(jobId, farmer);

        if (job.getStatus() != JobStatus.OPEN) {
            throw new IllegalArgumentException(
                    "Only OPEN jobs can be updated");
        }

        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        if (request.requiredWorkers() < job.getVacanciesFilled()) {
            throw new IllegalArgumentException(
                    "Required workers cannot be less than already filled vacancies");
        }

        job.setTitle(request.title());
        job.setDescription(request.description());
        job.setCategory(request.category());
        job.setWagePerDay(request.wagePerDay());
        job.setStartDate(request.startDate());
        job.setEndDate(request.endDate());
        job.setRequiredWorkers(request.requiredWorkers());
        job.setVillage(request.village());
        job.setDistrict(request.district());
        job.setState(request.state());
        job.setPinCode(request.pinCode());

        return mapToResponse(job);
    }

    @Transactional
    public JobResponse closeJob(Long jobId, String email) {

        User farmer = getFarmer(email);
        Job job = getOwnedJob(jobId, farmer);

        if (job.getStatus() != JobStatus.OPEN) {
            throw new IllegalArgumentException(
                    "Only OPEN jobs can be closed");
        }

        job.setStatus(JobStatus.CLOSED);

        return mapToResponse(job);
    }

    @Transactional
    public JobResponse cancelJob(Long jobId, String email) {

        User farmer = getFarmer(email);
        Job job = getOwnedJob(jobId, farmer);

        if (job.getStatus() == JobStatus.CANCELLED
                || job.getStatus() == JobStatus.CLOSED
                || job.getStatus() == JobStatus.FILLED) {
            throw new IllegalArgumentException(
                    "This job cannot be cancelled");
        }

        job.setStatus(JobStatus.CANCELLED);

        return mapToResponse(job);
    }

    private User getFarmer(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!user.getRoles().contains(Role.FARMER)) {
            throw new IllegalArgumentException(
                    "Only farmers can manage jobs");
        }

        return user;
    }

    private Job getOwnedJob(Long jobId, User farmer) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found"));

        if (!job.getFarmer().getId().equals(farmer.getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to manage this job");
        }

        return job;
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
