package com.hostel.service;

import com.hostel.dto.ComplaintDTO;
import com.hostel.entity.*;
import com.hostel.exception.ResourceNotFoundException;
import com.hostel.repository.ComplaintRepository;
import com.hostel.repository.StudentRepository;
import com.hostel.service.impl.ComplaintServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ComplaintService Unit Tests")
class ComplaintServiceTest {

    @Mock private ComplaintRepository complaintRepository;
    @Mock private StudentRepository   studentRepository;

    @InjectMocks private ComplaintServiceImpl complaintService;

    private Student  sampleStudent;
    private Complaint sampleComplaint;
    private ComplaintDTO sampleDTO;

    @BeforeEach
    void setUp() {
        sampleStudent = Student.builder()
                .id(1L).firstName("John").lastName("Doe")
                .email("john@test.com").phone("9876543210")
                .gender(Student.Gender.MALE).studentId("STU-2024-001")
                .status(Student.StudentStatus.ACTIVE)
                .build();

        sampleComplaint = Complaint.builder()
                .id(1L).student(sampleStudent)
                .category(Complaint.ComplaintCategory.PLUMBING)
                .subject("Leaking tap").description("Tap leaks constantly")
                .status(Complaint.ComplaintStatus.PENDING)
                .priority(Complaint.Priority.HIGH)
                .build();

        sampleDTO = ComplaintDTO.builder()
                .category(Complaint.ComplaintCategory.PLUMBING)
                .subject("Leaking tap")
                .description("Tap leaks constantly")
                .priority(Complaint.Priority.HIGH)
                .build();
    }

    // ── raise ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("raise should create complaint with PENDING status")
    void raise_shouldCreateComplaint_withPendingStatus() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

        Complaint result = complaintService.raise(sampleDTO, 1L);

        assertThat(result.getStatus()).isEqualTo(Complaint.ComplaintStatus.PENDING);
        assertThat(result.getSubject()).isEqualTo("Leaking tap");
        assertThat(result.getStudent()).isEqualTo(sampleStudent);
        verify(complaintRepository).save(any(Complaint.class));
    }

    @Test
    @DisplayName("raise should throw when student not found")
    void raise_shouldThrow_whenStudentNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> complaintService.raise(sampleDTO, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("raise should default priority to MEDIUM when null")
    void raise_shouldDefaultPriority_whenNull() {
        sampleDTO.setPriority(null);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

        Complaint result = complaintService.raise(sampleDTO, 1L);

        assertThat(result.getPriority()).isEqualTo(Complaint.Priority.MEDIUM);
    }

    // ── updateStatus ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateStatus should change status and set admin remark")
    void updateStatus_shouldChangeStatus() {
        when(complaintRepository.findById(1L)).thenReturn(Optional.of(sampleComplaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

        Complaint result = complaintService.updateStatus(1L, Complaint.ComplaintStatus.RESOLVED, "Fixed the tap");

        assertThat(result.getStatus()).isEqualTo(Complaint.ComplaintStatus.RESOLVED);
        assertThat(result.getAdminRemark()).isEqualTo("Fixed the tap");
        assertThat(result.getResolvedAt()).isNotNull();
    }

    @Test
    @DisplayName("updateStatus to IN_PROGRESS should not set resolvedAt")
    void updateStatus_toInProgress_shouldNotSetResolvedAt() {
        when(complaintRepository.findById(1L)).thenReturn(Optional.of(sampleComplaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

        Complaint result = complaintService.updateStatus(1L, Complaint.ComplaintStatus.IN_PROGRESS, "Working on it");

        assertThat(result.getStatus()).isEqualTo(Complaint.ComplaintStatus.IN_PROGRESS);
        assertThat(result.getResolvedAt()).isNull();
    }

    @Test
    @DisplayName("updateStatus should throw when complaint not found")
    void updateStatus_shouldThrow_whenNotFound() {
        when(complaintRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> complaintService.updateStatus(99L, Complaint.ComplaintStatus.RESOLVED, ""))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── findByStudentId ───────────────────────────────────────────────────────

    @Test
    @DisplayName("findByStudentId should return complaints for student")
    void findByStudentId_shouldReturnComplaints() {
        when(complaintRepository.findByStudentIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(sampleComplaint));

        List<Complaint> result = complaintService.findByStudentId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSubject()).isEqualTo("Leaking tap");
    }

    // ── countPending ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("countPending should return count from repository")
    void countPending_shouldReturnCount() {
        when(complaintRepository.countByStatus(Complaint.ComplaintStatus.PENDING)).thenReturn(5L);

        long count = complaintService.countPending();

        assertThat(count).isEqualTo(5L);
    }

    // ── toDTO ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("toDTO should map all fields correctly")
    void toDTO_shouldMapFields() {
        ComplaintDTO dto = complaintService.toDTO(sampleComplaint);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getStudentId()).isEqualTo(1L);
        assertThat(dto.getStudentName()).isEqualTo("John Doe");
        assertThat(dto.getCategory()).isEqualTo(Complaint.ComplaintCategory.PLUMBING);
        assertThat(dto.getSubject()).isEqualTo("Leaking tap");
        assertThat(dto.getStatus()).isEqualTo(Complaint.ComplaintStatus.PENDING);
    }
}
