
package com.krushisaheli.complaint.repository;

import com.krushisaheli.complaint.entity.Complaint;
import com.krushisaheli.complaint.enums.ComplaintStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    // Get complaints submitted by a particular user
    List<Complaint> findByComplainant_IdOrderByCreatedAtDesc(Long complainantId);

    // Get complaints against a particular user
    List<Complaint> findByAgainstUser_IdOrderByCreatedAtDesc(Long userId);

    // Get complaints by status
    List<Complaint> findByStatusOrderByCreatedAtDesc(ComplaintStatus status);

    // Get all complaints submitted by a user with a specific status
    List<Complaint> findByComplainant_IdAndStatusOrderByCreatedAtDesc(
            Long complainantId,
            ComplaintStatus status
    );

    // Find a complaint belonging to a particular complainant
    Optional<Complaint> findByIdAndComplainant_Id(
            Long complaintId,
            Long complainantId
    );

    // Count complaints by status
    long countByStatus(ComplaintStatus status);

}
