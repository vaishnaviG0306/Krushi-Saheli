
package com.krushisaheli.complaint.service;

import com.krushisaheli.complaint.dto.AdminComplaintUpdateRequest;
import com.krushisaheli.complaint.dto.ComplaintResponse;
import com.krushisaheli.complaint.dto.CreateComplaintRequest;
import com.krushisaheli.complaint.entity.Complaint;
import com.krushisaheli.complaint.enums.ComplaintCategory;
import com.krushisaheli.complaint.enums.ComplaintStatus;
import com.krushisaheli.complaint.repository.ComplaintRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceTest {

    private static final String FARMER_EMAIL = "farmer@test.com";
    private static final String ADMIN_EMAIL = "admin@test.com";

    private static final Long FARMER_ID = 10L;
    private static final Long REPORTED_USER_ID = 20L;
    private static final Long COMPLAINT_ID = 100L;

    private static final ComplaintCategory CATEGORY =
            ComplaintCategory.values()[0];

    private static final ComplaintStatus STATUS =
            ComplaintStatus.values()[0];

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ComplaintService complaintService;

    private User createUser() {
        return mock(User.class);
    }

    private void stubRole(User user, Role role) {
        when(user.getRoles()).thenReturn(Set.of(role));
    }

    private void stubIdentity(User user, Long id, String name) {
        when(user.getId()).thenReturn(id);
        when(user.getFullName()).thenReturn(name);
    }

    private void authenticateFarmer(User farmer) {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));
    }

    private void authenticateAdmin(User admin) {
        when(userRepository.findByEmail(ADMIN_EMAIL))
                .thenReturn(Optional.of(admin));
    }

    private Complaint createComplaint(
            User complainant,
            Long complaintId
    ) {
        Complaint complaint = new Complaint();

        complaint.setId(complaintId);
        complaint.setComplainant(complainant);
        complaint.setCategory(CATEGORY);
        complaint.setSubject("Test complaint");
        complaint.setDescription("Test complaint description");
        complaint.setStatus(STATUS);

        return complaint;
    }

    @Test
    void createComplaintSuccessfully() {

        User farmer = createUser();

        stubRole(farmer, Role.FARMER);
        stubIdentity(farmer, FARMER_ID, "Test Farmer");
        authenticateFarmer(farmer);

        CreateComplaintRequest request = new CreateComplaintRequest(
                null,
                CATEGORY,
                "  Poor service  ",
                "  Service issue description  "
        );

        when(complaintRepository.save(any(Complaint.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ComplaintResponse response =
                complaintService.createComplaint(request, FARMER_EMAIL);

        ArgumentCaptor<Complaint> captor =
                ArgumentCaptor.forClass(Complaint.class);

        verify(complaintRepository).save(captor.capture());

        Complaint savedComplaint = captor.getValue();

        assertEquals(farmer, savedComplaint.getComplainant());
        assertEquals(CATEGORY, savedComplaint.getCategory());
        assertEquals("Poor service", savedComplaint.getSubject());
        assertEquals(
                "Service issue description",
                savedComplaint.getDescription()
        );
        assertEquals(ComplaintStatus.OPEN, savedComplaint.getStatus());

        assertEquals(FARMER_ID, response.complainantId());
        assertEquals("Test Farmer", response.complainantName());
        assertEquals("Poor service", response.subject());
        assertEquals(ComplaintStatus.OPEN, response.status());
    }

    @Test
    void createComplaintAgainstAnotherUserSuccessfully() {

        User farmer = createUser();
        User reportedUser = createUser();

        stubRole(farmer, Role.FARMER);
        stubIdentity(farmer, FARMER_ID, "Test Farmer");
        stubIdentity(reportedUser, REPORTED_USER_ID, "Reported Worker");

        authenticateFarmer(farmer);

        when(userRepository.findById(REPORTED_USER_ID))
                .thenReturn(Optional.of(reportedUser));

        CreateComplaintRequest request = new CreateComplaintRequest(
                REPORTED_USER_ID,
                CATEGORY,
                "Reported issue",
                "Issue description"
        );

        when(complaintRepository.save(any(Complaint.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ComplaintResponse response =
                complaintService.createComplaint(request, FARMER_EMAIL);

        assertEquals(REPORTED_USER_ID, response.againstUserId());
        assertEquals("Reported Worker", response.againstUserName());

        verify(userRepository).findById(REPORTED_USER_ID);
        verify(complaintRepository).save(any(Complaint.class));
    }

    @Test
    void adminCannotSubmitComplaint() {

        User admin = createUser();

        stubRole(admin, Role.ADMIN);
        authenticateFarmer(admin);

        CreateComplaintRequest request = new CreateComplaintRequest(
                null,
                CATEGORY,
                "Complaint",
                "Description"
        );

        assertThrows(
                AccessDeniedException.class,
                () -> complaintService.createComplaint(
                        request,
                        FARMER_EMAIL
                )
        );

        verify(complaintRepository, never()).save(any());
    }

    @Test
    void createComplaintRejectsReportingSelf() {

        User farmer = createUser();

        stubRole(farmer, Role.FARMER);
        when(farmer.getId()).thenReturn(FARMER_ID);

        authenticateFarmer(farmer);

        when(userRepository.findById(FARMER_ID))
                .thenReturn(Optional.of(farmer));

        CreateComplaintRequest request = new CreateComplaintRequest(
                FARMER_ID,
                CATEGORY,
                "Complaint",
                "Description"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> complaintService.createComplaint(
                        request,
                        FARMER_EMAIL
                )
        );

        verify(complaintRepository, never()).save(any());
    }

    @Test
    void createComplaintRejectsNonexistentReportedUser() {

        User farmer = createUser();

        stubRole(farmer, Role.FARMER);
        authenticateFarmer(farmer);

        when(userRepository.findById(REPORTED_USER_ID))
                .thenReturn(Optional.empty());

        CreateComplaintRequest request = new CreateComplaintRequest(
                REPORTED_USER_ID,
                CATEGORY,
                "Complaint",
                "Description"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> complaintService.createComplaint(
                        request,
                        FARMER_EMAIL
                )
        );

        verify(complaintRepository, never()).save(any());
    }

    @Test
    void getMyComplaintsSuccessfully() {

        User farmer = createUser();

        stubIdentity(farmer, FARMER_ID, "Test Farmer");
        authenticateFarmer(farmer);

        Complaint complaint = createComplaint(farmer, COMPLAINT_ID);

        when(complaintRepository
                .findByComplainant_IdOrderByCreatedAtDesc(FARMER_ID))
                .thenReturn(List.of(complaint));

        List<ComplaintResponse> responses =
                complaintService.getMyComplaints(FARMER_EMAIL);

        assertEquals(1, responses.size());
        assertEquals(COMPLAINT_ID, responses.get(0).complaintId());
        assertEquals(FARMER_ID, responses.get(0).complainantId());
        assertEquals("Test Farmer", responses.get(0).complainantName());

        verify(complaintRepository)
                .findByComplainant_IdOrderByCreatedAtDesc(FARMER_ID);
    }

    @Test
    void getMyComplaintsReturnsEmptyListWhenNoComplaintsExist() {

        User farmer = createUser();

        when(farmer.getId()).thenReturn(FARMER_ID);
        authenticateFarmer(farmer);

        when(complaintRepository
                .findByComplainant_IdOrderByCreatedAtDesc(FARMER_ID))
                .thenReturn(List.of());

        List<ComplaintResponse> responses =
                complaintService.getMyComplaints(FARMER_EMAIL);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void adminCanGetAllComplaints() {

        User admin = createUser();

        stubRole(admin, Role.ADMIN);
        authenticateAdmin(admin);

        when(complaintRepository.findAll())
                .thenReturn(List.of());

        List<ComplaintResponse> responses =
                complaintService.getAllComplaints(ADMIN_EMAIL);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(complaintRepository).findAll();
    }

    @Test
    void farmerCannotGetAllComplaints() {

        User farmer = createUser();

        stubRole(farmer, Role.FARMER);
        authenticateAdmin(farmer);

        assertThrows(
                AccessDeniedException.class,
                () -> complaintService.getAllComplaints(ADMIN_EMAIL)
        );

        verify(complaintRepository, never()).findAll();
    }

    @Test
    void adminCanFilterComplaintsByStatus() {

        User admin = createUser();

        stubRole(admin, Role.ADMIN);
        authenticateAdmin(admin);

        when(complaintRepository
                .findByStatusOrderByCreatedAtDesc(STATUS))
                .thenReturn(List.of());

        List<ComplaintResponse> responses =
                complaintService.getComplaintsByStatus(
                        STATUS,
                        ADMIN_EMAIL
                );

        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(complaintRepository)
                .findByStatusOrderByCreatedAtDesc(STATUS);
    }

    @Test
    void workerCannotFilterComplaintsByStatus() {

        User worker = createUser();

        stubRole(worker, Role.WORKER);
        authenticateAdmin(worker);

        assertThrows(
                AccessDeniedException.class,
                () -> complaintService.getComplaintsByStatus(
                        STATUS,
                        ADMIN_EMAIL
                )
        );

        verify(
                complaintRepository,
                never()
        ).findByStatusOrderByCreatedAtDesc(any());
    }

    @Test
    void adminCanUpdateComplaintStatusAndRemarks() {

        User admin = createUser();
        User farmer = createUser();

        stubRole(admin, Role.ADMIN);
        stubIdentity(farmer, FARMER_ID, "Test Farmer");
        authenticateAdmin(admin);

        Complaint complaint = createComplaint(farmer, COMPLAINT_ID);

        ComplaintStatus updatedStatus =
                ComplaintStatus.values()[
                        ComplaintStatus.values().length - 1
                        ];

        when(complaintRepository.findById(COMPLAINT_ID))
                .thenReturn(Optional.of(complaint));

        AdminComplaintUpdateRequest request =
                new AdminComplaintUpdateRequest(
                        updatedStatus,
                        "  Reviewed and resolved  "
                );

        ComplaintResponse response =
                complaintService.updateComplaint(
                        COMPLAINT_ID,
                        request,
                        ADMIN_EMAIL
                );

        assertEquals(updatedStatus, complaint.getStatus());
        assertEquals(
                "Reviewed and resolved",
                complaint.getAdminRemarks()
        );

        assertEquals(updatedStatus, response.status());
        assertEquals(
                "Reviewed and resolved",
                response.adminRemarks()
        );
    }

    @Test
    void adminCanUpdateStatusWithoutChangingExistingRemarks() {

        User admin = createUser();
        User farmer = createUser();

        stubRole(admin, Role.ADMIN);
        stubIdentity(farmer, FARMER_ID, "Test Farmer");
        authenticateAdmin(admin);

        Complaint complaint = createComplaint(farmer, COMPLAINT_ID);
        complaint.setAdminRemarks("Existing remarks");

        ComplaintStatus updatedStatus =
                ComplaintStatus.values()[
                        ComplaintStatus.values().length - 1
                        ];

        when(complaintRepository.findById(COMPLAINT_ID))
                .thenReturn(Optional.of(complaint));

        AdminComplaintUpdateRequest request =
                new AdminComplaintUpdateRequest(
                        updatedStatus,
                        null
                );

        ComplaintResponse response =
                complaintService.updateComplaint(
                        COMPLAINT_ID,
                        request,
                        ADMIN_EMAIL
                );

        assertEquals(updatedStatus, response.status());
        assertEquals(
                "Existing remarks",
                response.adminRemarks()
        );
    }

    @Test
    void updateComplaintRejectsNonexistentComplaint() {

        User admin = createUser();

        stubRole(admin, Role.ADMIN);
        authenticateAdmin(admin);

        when(complaintRepository.findById(COMPLAINT_ID))
                .thenReturn(Optional.empty());

        AdminComplaintUpdateRequest request =
                new AdminComplaintUpdateRequest(
                        STATUS,
                        "Remarks"
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> complaintService.updateComplaint(
                        COMPLAINT_ID,
                        request,
                        ADMIN_EMAIL
                )
        );
    }

    @Test
    void complaintOperationsRejectUnknownUser() {

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> complaintService.getMyComplaints(FARMER_EMAIL)
        );

        verify(complaintRepository, never())
                .findByComplainant_IdOrderByCreatedAtDesc(any());
    }
}
