
package com.krushisaheli.marketplace.repository;

import com.krushisaheli.marketplace.entity.Job;
import com.krushisaheli.marketplace.enums.JobStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface JobRepository extends
        JpaRepository<Job, Long>,
        JpaSpecificationExecutor<Job> {

    List<Job> findByFarmer_Id(Long farmerId);

    List<Job> findByStatus(JobStatus status);

    List<Job> findByFarmer_IdAndStatus(
            Long farmerId,
            JobStatus status
    );

    // Lock a job while processing worker acceptance
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT j FROM Job j WHERE j.id = :jobId")
    Optional<Job> findByIdForUpdate(@Param("jobId") Long jobId);
}
