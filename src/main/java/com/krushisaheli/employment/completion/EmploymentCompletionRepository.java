
package com.krushisaheli.employment.completion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmploymentCompletionRepository
        extends JpaRepository<EmploymentCompletion, Long> {

    // Find completion record for a particular application
    Optional<EmploymentCompletion> findByApplication_Id(
            Long applicationId
    );

    // Check whether completion record already exists
    boolean existsByApplication_Id(Long applicationId);

    // Find all completion records for a worker
    List<EmploymentCompletion> findByApplication_Worker_IdOrderByCreatedAtDesc(
            Long workerId
    );

    // Find all completion records for a farmer
    List<EmploymentCompletion> findByApplication_Job_Farmer_IdOrderByCreatedAtDesc(
            Long farmerId
    );

    // Count employment records by status
    long countByStatus(EmploymentCompletionStatus status);
}
