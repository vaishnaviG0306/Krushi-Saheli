
package com.krushisaheli.employment.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Find payment using employment application ID
    Optional<Payment> findByApplication_Id(Long applicationId);

    // Check whether a payment record already exists
    boolean existsByApplication_Id(Long applicationId);

    // Get all payments belonging to a worker
    List<Payment> findByApplication_Worker_IdOrderByCreatedAtDesc(
            Long workerId
    );

    // Get all payments belonging to a farmer's jobs
    List<Payment> findByApplication_Job_Farmer_IdOrderByCreatedAtDesc(
            Long farmerId
    );
}
