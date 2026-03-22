package com.ABC.ABC_FComplaintWebapp.service;

import com.ABC.ABC_FComplaintWebapp.model.Complaint;
import com.ABC.ABC_FComplaintWebapp.repositories.ComplaintRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Complaint Service Unit Tests")
class ComplaintServiceTest {

    @Mock
    private ComplaintRepo complaintRepository;

    @InjectMocks
    private ComplaintService complaintService;

    private Complaint complaint;
    private Complaint complaint2;
    private UUID id1;
    private UUID id2;

    @BeforeEach
    void setUp() {
        id1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
        id2 = UUID.fromString("22222222-2222-2222-2222-222222222222");

        complaint = new Complaint();
        complaint.setId(id1);
        complaint.setUserId(101);
        complaint.setUserName("Sarah Johnson");
        complaint.setTitle("ATM retained my card");
        complaint.setDescription("While withdrawing cash at the ATM on Oxford Street, the machine froze and retained my debit card.");
        complaint.setCategory("ATM Issue");
        complaint.setStatus("Pending");
        complaint.setCreatedAt(LocalDateTime.now());

        complaint2 = new Complaint();
        complaint2.setId(id2);
        complaint2.setUserId(102);
        complaint2.setUserName("Daniel Parker");
        complaint2.setTitle("Suspicious online transaction");
        complaint2.setDescription("I found an unauthorised £245 transaction on my account labelled as an online purchase I did not make.");
        complaint2.setCategory("Fraud");
        complaint2.setStatus("In Process");
        complaint2.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should create complaint successfully")
    void testCreateComplaintSuccess() {
        when(complaintRepository.save(any(Complaint.class))).thenReturn(complaint);

        Complaint result = complaintService.createComplaint(complaint, 101);

        assertNotNull(result);
        assertEquals("Sarah Johnson", result.getUserName());
        assertEquals("ATM Issue", result.getCategory());
        assertEquals("Pending", result.getStatus());
        verify(complaintRepository, times(1)).save(any(Complaint.class));
    }

    @Test
    @DisplayName("Should reject create when acting user does not match owner")
    void testCreateComplaintOwnershipMismatch() {
        assertThrows(IllegalStateException.class, () -> complaintService.createComplaint(complaint, 999));
        verify(complaintRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should set status to Pending when creating complaint")
    void testCreateComplaintSetsPendingStatus() {
        complaint.setStatus(null);
        when(complaintRepository.save(any(Complaint.class))).thenReturn(complaint);

        Complaint result = complaintService.createComplaint(complaint, 101);

        assertEquals("Pending", result.getStatus());
    }

    @Test
    @DisplayName("Should set createdAt timestamp when creating complaint")
    void testCreateComplaintSetsTimestamp() {
        when(complaintRepository.save(any(Complaint.class))).thenReturn(complaint);

        Complaint result = complaintService.createComplaint(complaint, 101);

        assertNotNull(result.getCreatedAt());
        assertTrue(result.getCreatedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    @DisplayName("Should update admin response successfully")
    void testUpdateAdminResponseSuccess() {
        String adminResponse = "A replacement card has been issued and will arrive within 3–5 working days.";
        complaint.setAdminResponse(adminResponse);
        complaint.setStatus("Closed");
        complaint.setUpdatedAt(LocalDateTime.now());

        when(complaintRepository.findById(id1)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenReturn(complaint);

        Complaint result = complaintService.updateAdminResponse(id1, adminResponse, "Closed", 1);

        assertNotNull(result);
        assertEquals(adminResponse, result.getAdminResponse());
        assertEquals("Closed", result.getStatus());
        assertNotNull(result.getUpdatedAt());
        verify(complaintRepository, times(1)).findById(id1);
        verify(complaintRepository, times(1)).save(any(Complaint.class));
    }

    @Test
    @DisplayName("Should return null when complaint not found for update")
    void testUpdateAdminResponseComplaintNotFound() {
        UUID missing = UUID.fromString("99999999-9999-9999-9999-999999999999");
        when(complaintRepository.findById(missing)).thenReturn(Optional.empty());

        Complaint result = complaintService.updateAdminResponse(missing, "Test response", "Closed", 1);

        assertNull(result);
        verify(complaintRepository, times(1)).findById(missing);
        verify(complaintRepository, never()).save(any(Complaint.class));
    }

    @Test
    @DisplayName("Should only update admin response and status, not other fields")
    void testUpdateAdminResponseDoesNotModifyOtherFields() {
        String originalTitle = complaint.getTitle();
        String originalDescription = complaint.getDescription();
        String newAdminResponse = "Updated response";

        complaint.setAdminResponse(newAdminResponse);
        complaint.setStatus("In Process");

        when(complaintRepository.findById(id1)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenReturn(complaint);

        Complaint result = complaintService.updateAdminResponse(id1, newAdminResponse, "In Process", 1);

        assertEquals(originalTitle, result.getTitle());
        assertEquals(originalDescription, result.getDescription());
        assertEquals(newAdminResponse, result.getAdminResponse());
    }

    @Test
    @DisplayName("Should get complaint by ID successfully")
    void testGetComplaintByIdSuccess() {
        when(complaintRepository.findById(id1)).thenReturn(Optional.of(complaint));

        Complaint result = complaintService.getComplaintById(id1);

        assertNotNull(result);
        assertEquals(id1, result.getId());
        assertEquals("Sarah Johnson", result.getUserName());
        verify(complaintRepository, times(1)).findById(id1);
    }

    @Test
    @DisplayName("Should return null when complaint not found by ID")
    void testGetComplaintByIdNotFound() {
        UUID missing = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        when(complaintRepository.findById(missing)).thenReturn(Optional.empty());

        Complaint result = complaintService.getComplaintById(missing);

        assertNull(result);
        verify(complaintRepository, times(1)).findById(missing);
    }

    @Test
    @DisplayName("Should get all complaints successfully")
    void testGetAllComplaintsSuccess() {
        List<Complaint> complaints = Arrays.asList(complaint, complaint2);
        when(complaintRepository.findAllByOrderByCreatedAtDesc()).thenReturn(complaints);

        List<Complaint> result = complaintService.getAllComplaints();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Sarah Johnson", result.get(0).getUserName());
        verify(complaintRepository, times(1)).findAllByOrderByCreatedAtDesc();
    }

    @Test
    @DisplayName("Should return empty list when no complaints exist")
    void testGetAllComplaintsEmpty() {
        when(complaintRepository.findAllByOrderByCreatedAtDesc()).thenReturn(Arrays.asList());

        List<Complaint> result = complaintService.getAllComplaints();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(complaintRepository, times(1)).findAllByOrderByCreatedAtDesc();
    }

    @Test
    @DisplayName("Should get complaints by status successfully")
    void testGetComplaintsByStatusSuccess() {
        List<Complaint> pendingComplaints = Arrays.asList(complaint);
        when(complaintRepository.findByStatus("Pending")).thenReturn(pendingComplaints);

        List<Complaint> result = complaintService.getComplaintsByStatus("Pending");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Pending", result.get(0).getStatus());
        verify(complaintRepository, times(1)).findByStatus("Pending");
    }

    @Test
    @DisplayName("Should reject invalid status when querying by status")
    void testGetComplaintsByStatusNotFound() {
        assertThrows(IllegalArgumentException.class, () -> complaintService.getComplaintsByStatus("NonExistent"));
    }

    @Test
    @DisplayName("Should get complaints by user ID successfully")
    void testGetComplaintsByUserIdSuccess() {
        List<Complaint> userComplaints = Arrays.asList(complaint);
        when(complaintRepository.findByUserIdOrderByCreatedAtDesc(101)).thenReturn(userComplaints);

        List<Complaint> result = complaintService.getComplaintsByUserId(101, 101);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(101, result.get(0).getUserId());
        verify(complaintRepository, times(1)).findByUserIdOrderByCreatedAtDesc(101);
    }

    @Test
    @DisplayName("Should reject list when acting user does not match")
    void testGetComplaintsByUserIdOwnership() {
        assertThrows(IllegalStateException.class, () -> complaintService.getComplaintsByUserId(101, 999));
        verify(complaintRepository, never()).findByUserIdOrderByCreatedAtDesc(anyInt());
    }

    @Test
    @DisplayName("Should return empty list when user has no complaints")
    void testGetComplaintsByUserIdNoComplaints() {
        when(complaintRepository.findByUserIdOrderByCreatedAtDesc(999)).thenReturn(Arrays.asList());

        List<Complaint> result = complaintService.getComplaintsByUserId(999, 999);

        assertNotNull(result);
        assertEquals(0, result.size());
    }
}
