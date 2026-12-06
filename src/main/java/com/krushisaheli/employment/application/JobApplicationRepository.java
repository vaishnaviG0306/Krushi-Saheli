
package com.krushisaheli.employment.application;

import com.krushisaheli.marketplace.enums.ApplicationStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository
        extends JpaRepository<JobApplication, Long> {

    boolean existsByJob_IdAndWorker_Id(
            Long jobId,
            Long workerId
    );

    List<JobApplication> findByWorker_IdOrderByAppliedAtDesc(
            Long workerId
    );

    List<JobApplication> findByJob_IdOrderByAppliedAtDesc(
            Long jobId
    );

    List<JobApplication> findByJob_IdAndStatus(
            Long jobId,
            ApplicationStatus status
    );

    List<JobApplication> findByStatusOrderByAppliedAtDesc(
            ApplicationStatus status
    );

    Optional<JobApplication> findByIdAndWorker_Id(
            Long applicationId,
            Long workerId
    );

    Optional<JobApplication> findByIdAndJob_Farmer_Id(
            Long applicationId,
            Long farmerId
    );

    long countByJob_IdAndStatus(
            Long jobId,
            ApplicationStatus status
    );

    Optional<JobApplication> findByJob_IdAndWorker_IdAndStatus(
            Long jobId,
            Long workerId,
            ApplicationStatus status
    );
    long countByStatus(ApplicationStatus status);
}
