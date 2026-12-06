
package com.krushisaheli.complaint.service;

import com.krushisaheli.complaint.dto.AdminComplaintUpdateRequest;
import com.krushisaheli.complaint.dto.ComplaintResponse;
import com.krushisaheli.complaint.dto.CreateComplaintRequest;
import com.krushisaheli.complaint.entity.Complaint;
import com.krushisaheli.complaint.enums.ComplaintStatus;
import com.krushisaheli.complaint.repository.ComplaintRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;

    public ComplaintService(
            ComplaintRepository complaintRepository,
            UserRepository userRepository
    ) {
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
    }

    // Submit a complaint
    public ComplaintResponse createComplaint(
            CreateComplaintRequest request,
            String email
    ) {
        User complainant = getUserByEmail(email);

        if (!complainant.getRoles().contains(Role.FARMER)
                && !complainant.getRoles().contains(Role.WORKER)) {
            throw new AccessDeniedException(
                    "Only farmers and workers can submit complaints"
            );
        }

        Complaint complaint = new Complaint();

        complaint.setComplainant(complainant);
        complaint.setCategory(request.category());
        complaint.setSubject(request.subject().trim());
        complaint.setDescription(request.description().trim());
        complaint.setStatus(ComplaintStatus.OPEN);

        if (request.againstUserId() != null) {

            User againstUser = userRepository.findById(request.againstUserId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Reported user not found")
                    );

            if (againstUser.getId().equals(complainant.getId())) {
                throw new IllegalArgumentException(
                        "You cannot report yourself"
                );
            }

            complaint.setAgainstUser(againstUser);
        }

        Complaint savedComplaint = complaintRepository.save(complaint);

        return mapToResponse(savedComplaint);
    }

    // Get complaints submitted by the logged-in user
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getMyComplaints(String email) {

        User user = getUserByEmail(email);

        return complaintRepository
                .findByComplainant_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get all complaints (Admin only)
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getAllComplaints(String email) {

        User admin = getUserByEmail(email);
        requireAdmin(admin);

        return complaintRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Filter complaints by status (Admin only)
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getComplaintsByStatus(
            ComplaintStatus status,
            String email
    ) {
        User admin = getUserByEmail(email);
        requireAdmin(admin);

        return complaintRepository
                .findByStatusOrderByCreatedAtDesc(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update complaint status (Admin only)
    public ComplaintResponse updateComplaint(
            Long complaintId,
            AdminComplaintUpdateRequest request,
            String email
    ) {
        User admin = getUserByEmail(email);
        requireAdmin(admin);

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Complaint not found")
                );

        complaint.setStatus(request.status());

        if (request.adminRemarks() != null) {
            complaint.setAdminRemarks(request.adminRemarks().trim());
        }

        return mapToResponse(complaint);
    }

    // Get user by email
    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );
    }

    // Verify administrator role
    private void requireAdmin(User user) {

        if (!user.getRoles().contains(Role.ADMIN)) {
            throw new AccessDeniedException(
                    "Only administrators can perform this action"
            );
        }
    }

    // Convert entity to response DTO
    private ComplaintResponse mapToResponse(Complaint complaint) {

        User complainant = complaint.getComplainant();
        User againstUser = complaint.getAgainstUser();

        return new ComplaintResponse(
                complaint.getId(),
                complainant.getId(),
                complainant.getFullName(),
                againstUser != null ? againstUser.getId() : null,
                againstUser != null ? againstUser.getFullName() : null,
                complaint.getCategory(),
                complaint.getSubject(),
                complaint.getDescription(),
                complaint.getStatus(),
                complaint.getAdminRemarks(),
                complaint.getCreatedAt(),
                complaint.getUpdatedAt()
        );
    }
}
