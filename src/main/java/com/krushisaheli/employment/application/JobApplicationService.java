
package com.krushisaheli.employment.application;
import java.util.List;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.ApplicationStatus;
import com.krushisaheli.marketplace.enums.JobStatus;
import com.krushisaheli.marketplace.repository.JobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public JobApplicationService(
            JobApplicationRepository applicationRepository,
            JobRepository jobRepository,
            UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ApplicationResponse applyForJob(
            Long jobId,
            String email,
            ApplyJobRequest request) {

        User worker = getWorker(email);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found"));

        if (job.getStatus() != JobStatus.OPEN) {
            throw new IllegalArgumentException(
                    "Applications are not accepted for this job");
        }

        if (job.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Applications are closed because this job has already started");
        }

        if (job.getVacanciesFilled() >= job.getRequiredWorkers()) {
            throw new IllegalArgumentException(
                    "No vacancies are available for this job");
        }

        if (job.getFarmer().getId().equals(worker.getId())) {
            throw new IllegalArgumentException(
                    "Farmers cannot apply for their own jobs");
        }

        if (applicationRepository.existsByJob_IdAndWorker_Id(
                jobId, worker.getId())) {
            throw new IllegalArgumentException(
                    "You have already applied for this job");
        }

        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setWorker(worker);
        application.setStatus(ApplicationStatus.PENDING);
        application.setCoverMessage(request.coverMessage());

        JobApplication savedApplication =
                applicationRepository.save(application);

        return mapToResponse(savedApplication);
    }
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications(String email) {

        User worker = getWorker(email);

        return applicationRepository
                .findByWorker_IdOrderByAppliedAtDesc(worker.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Transactional
    public ApplicationResponse withdrawApplication(
            Long applicationId,
            String email) {

        User worker = getWorker(email);

        JobApplication application =
                applicationRepository
                        .findByIdAndWorker_Id(
                                applicationId,
                                worker.getId()
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Application not found"
                                ));

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending applications can be withdrawn"
            );
        }

        application.setStatus(ApplicationStatus.WITHDRAWN);

        return mapToResponse(application);
    }

    @Transactional(readOnly = true)
    public java.util.List<ApplicationResponse> getApplicantsForJob(
            Long jobId,
            String email) {

        User farmer = getFarmer(email);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found"));

        if (!job.getFarmer().getId().equals(farmer.getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to view these applicants");
        }

        return applicationRepository
                .findByJob_IdOrderByAppliedAtDesc(jobId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private User getFarmer(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!user.getRoles().contains(Role.FARMER)) {
            throw new IllegalArgumentException(
                    "Only farmers can view job applicants");
        }

        return user;
    }

    @Transactional
    public ApplicationResponse acceptApplication(
            Long jobId,
            Long applicationId,
            String email) {

        User farmer = getFarmer(email);

        // Lock the job row during acceptance
        Job job = jobRepository.findByIdForUpdate(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found"));

        if (!job.getFarmer().getId().equals(farmer.getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to manage this job");
        }

        if (job.getStatus() != JobStatus.OPEN) {
            throw new IllegalArgumentException(
                    "This job is not accepting workers");
        }

        JobApplication application =
                applicationRepository
                        .findByIdAndJob_Farmer_Id(
                                applicationId,
                                farmer.getId()
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Application not found"));

        if (!application.getJob().getId().equals(jobId)) {
            throw new IllegalArgumentException(
                    "This application does not belong to this job");
        }

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending applications can be accepted");
        }

        if (job.getVacanciesFilled() >= job.getRequiredWorkers()) {
            throw new IllegalArgumentException(
                    "No vacancies are available");
        }

        application.setStatus(ApplicationStatus.ACCEPTED);

        job.setVacanciesFilled(job.getVacanciesFilled() + 1);

        if (job.getVacanciesFilled() >= job.getRequiredWorkers()) {
            job.setStatus(JobStatus.FILLED);
        }

        return mapToResponse(application);
    }

    @Transactional
    public ApplicationResponse rejectApplication(
            Long jobId,
            Long applicationId,
            String email) {

        User farmer = getFarmer(email);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found"));

        if (!job.getFarmer().getId().equals(farmer.getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to manage this job");
        }

        JobApplication application =
                applicationRepository
                        .findByIdAndJob_Farmer_Id(
                                applicationId,
                                farmer.getId()
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Application not found"));

        if (!application.getJob().getId().equals(jobId)) {
            throw new IllegalArgumentException(
                    "This application does not belong to this job");
        }

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending applications can be rejected");
        }

        application.setStatus(ApplicationStatus.REJECTED);

        return mapToResponse(application);
    }

    private User getWorker(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!user.getRoles().contains(Role.WORKER)) {
            throw new IllegalArgumentException(
                    "Only workers can apply for jobs");
        }

        return user;
    }

    private ApplicationResponse mapToResponse(
            JobApplication application) {

        return new ApplicationResponse(
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getWorker().getId(),
                application.getWorker().getFullName(),
                application.getStatus(),
                application.getCoverMessage(),
                application.getAppliedAt(),
                application.getUpdatedAt()
        );
    }
}
