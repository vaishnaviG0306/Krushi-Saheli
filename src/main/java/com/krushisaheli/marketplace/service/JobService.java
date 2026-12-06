
package com.krushisaheli.marketplace.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.dto.JobRequest;
import com.krushisaheli.marketplace.dto.JobResponse;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public JobService(
            JobRepository jobRepository,
            UserRepository userRepository) {

        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    // Create a new agricultural job
    @Transactional
    public JobResponse createJob(
            String email,
            JobRequest request) {

        User farmer = getFarmer(email);

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        Job job = new Job();

        job.setFarmer(farmer);
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setCategory(request.getCategory());
        job.setWagePerDay(request.getWagePerDay());
        job.setStartDate(request.getStartDate());
        job.setEndDate(request.getEndDate());
        job.setRequiredWorkers(request.getRequiredWorkers());
        job.setVacanciesFilled(0);
        job.setVillage(request.getVillage());
        job.setDistrict(request.getDistrict());
        job.setState(request.getState());
        job.setPinCode(request.getPinCode());
        job.setStatus(JobStatus.OPEN);

        Job savedJob = jobRepository.save(job);

        return mapToResponse(savedJob);
    }

    // Get a particular job
    @Transactional(readOnly = true)
    public JobResponse getJobById(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found"));

        return mapToResponse(job);
    }

    // Get all jobs posted by the logged-in farmer
    @Transactional(readOnly = true)
    public List<JobResponse> getMyJobs(String email) {

        User farmer = getFarmer(email);

        return jobRepository.findByFarmer_Id(farmer.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Verify farmer role
    private User getFarmer(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!user.getRoles().contains(Role.FARMER)) {
            throw new IllegalArgumentException(
                    "Only farmers can perform this operation");
        }

        return user;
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
