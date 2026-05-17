package com.hostel.service;

import com.hostel.dto.StudentDTO;
import com.hostel.entity.*;
import com.hostel.exception.ResourceNotFoundException;
import com.hostel.repository.*;
import com.hostel.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StudentService Unit Tests")
class StudentServiceTest {

    @Mock private StudentRepository studentRepository;
    @Mock private RoomRepository    roomRepository;
    @Mock private UserRepository    userRepository;

    @InjectMocks private StudentServiceImpl studentService;

    private Student  sampleStudent;
    private Room     sampleRoom;
    private User     sampleUser;
    private StudentDTO sampleDTO;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L).username("john.doe")
                .email("john@test.com").role(User.Role.STUDENT).enabled(true)
                .build();

        sampleRoom = Room.builder()
                .id(1L).roomNumber("101").floor(1)
                .roomType(Room.RoomType.DOUBLE).capacity(2).occupied(0)
                .status(Room.RoomStatus.AVAILABLE)
                .build();

        sampleStudent = Student.builder()
                .id(1L).user(sampleUser).studentId("STU-2024-001")
                .firstName("John").lastName("Doe")
                .gender(Student.Gender.MALE).phone("9876543210")
                .email("john@test.com").admissionDate(LocalDate.now())
                .status(Student.StudentStatus.ACTIVE)
                .build();

        sampleDTO = StudentDTO.builder()
                .firstName("John").lastName("Doe")
                .gender(Student.Gender.MALE).phone("9876543210")
                .email("john@test.com")
                .build();
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findById should return student when found")
    void findById_shouldReturnStudent_whenExists() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));

        Optional<Student> result = studentService.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getStudentId()).isEqualTo("STU-2024-001");
        assertThat(result.get().getFirstName()).isEqualTo("John");
    }

    @Test
    @DisplayName("findById should return empty when student not found")
    void findById_shouldReturnEmpty_whenNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Student> result = studentService.findById(99L);

        assertThat(result).isEmpty();
    }

    // ── update ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("update should persist changes")
    void update_shouldPersistChanges() {
        sampleDTO.setFirstName("Johnny");
        sampleDTO.setPhone("9999999999");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student updated = studentService.update(1L, sampleDTO);

        assertThat(updated.getFirstName()).isEqualTo("Johnny");
        assertThat(updated.getPhone()).isEqualTo("9999999999");
        verify(studentRepository).save(sampleStudent);
    }

    @Test
    @DisplayName("update should throw ResourceNotFoundException when student not found")
    void update_shouldThrow_whenStudentNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.update(99L, sampleDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── allocateRoom ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("allocateRoom should assign room and increment occupancy")
    void allocateRoom_shouldAssignRoom_andIncrementOccupied() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(roomRepository.findById(1L)).thenReturn(Optional.of(sampleRoom));
        when(roomRepository.save(any(Room.class))).thenAnswer(inv -> inv.getArgument(0));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        studentService.allocateRoom(1L, 1L);

        assertThat(sampleStudent.getRoom()).isEqualTo(sampleRoom);
        assertThat(sampleRoom.getOccupied()).isEqualTo(1);
        verify(roomRepository).save(sampleRoom);
        verify(studentRepository).save(sampleStudent);
    }

    @Test
    @DisplayName("allocateRoom should throw when room is full")
    void allocateRoom_shouldThrow_whenRoomFull() {
        sampleRoom.setOccupied(2); // Already at capacity
        sampleRoom.setStatus(Room.RoomStatus.FULL);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(roomRepository.findById(1L)).thenReturn(Optional.of(sampleRoom));

        assertThatThrownBy(() -> studentService.allocateRoom(1L, 1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not available");
    }

    // ── vacateRoom ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("vacateRoom should clear room and decrement occupancy")
    void vacateRoom_shouldClearRoom_andDecrementOccupied() {
        sampleStudent.setRoom(sampleRoom);
        sampleRoom.setOccupied(1);
        sampleRoom.setStatus(Room.RoomStatus.FULL);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(roomRepository.save(any(Room.class))).thenAnswer(inv -> inv.getArgument(0));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        studentService.vacateRoom(1L);

        assertThat(sampleStudent.getRoom()).isNull();
        assertThat(sampleRoom.getOccupied()).isEqualTo(0);
        assertThat(sampleRoom.getStatus()).isEqualTo(Room.RoomStatus.AVAILABLE);
    }

    // ── toDTO ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("toDTO should correctly map all student fields")
    void toDTO_shouldMapAllFields() {
        sampleStudent.setRoom(sampleRoom);

        StudentDTO dto = studentService.toDTO(sampleStudent);

        assertThat(dto.getStudentId()).isEqualTo("STU-2024-001");
        assertThat(dto.getFirstName()).isEqualTo("John");
        assertThat(dto.getLastName()).isEqualTo("Doe");
        assertThat(dto.getGender()).isEqualTo(Student.Gender.MALE);
        assertThat(dto.getRoomId()).isEqualTo(1L);
        assertThat(dto.getRoomNumber()).isEqualTo("101");
    }

    // ── delete ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("delete should mark student as CHECKED_OUT")
    void delete_shouldMarkCheckedOut() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        studentService.delete(1L);

        assertThat(sampleStudent.getStatus()).isEqualTo(Student.StudentStatus.CHECKED_OUT);
        verify(studentRepository).save(sampleStudent);
    }

    // ── findAll ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findAll (pageable) should delegate to repository")
    void findAll_shouldDelegateToRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> page = new PageImpl<>(List.of(sampleStudent));
        when(studentRepository.findAllActive(pageable)).thenReturn(page);

        Page<Student> result = studentService.findAll(pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualTo("John");
    }
}
