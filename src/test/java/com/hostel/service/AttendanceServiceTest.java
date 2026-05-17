package com.hostel.service;

import com.hostel.entity.*;
import com.hostel.exception.ResourceNotFoundException;
import com.hostel.repository.AttendanceRepository;
import com.hostel.repository.StudentRepository;
import com.hostel.service.impl.AttendanceServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AttendanceService Unit Tests")
class AttendanceServiceTest {

    @Mock private AttendanceRepository attendanceRepository;
    @Mock private StudentRepository    studentRepository;

    @InjectMocks private AttendanceServiceImpl attendanceService;

    private Student   sampleStudent;
    private Attendance sampleAttendance;
    private LocalDate  today;

    @BeforeEach
    void setUp() {
        today = LocalDate.now();

        sampleStudent = Student.builder()
                .id(1L).firstName("John").lastName("Doe")
                .email("john@test.com").phone("9876543210")
                .gender(Student.Gender.MALE).studentId("STU-2024-001")
                .status(Student.StudentStatus.ACTIVE)
                .build();

        sampleAttendance = Attendance.builder()
                .id(1L).student(sampleStudent).date(today)
                .status(Attendance.AttendanceStatus.PRESENT)
                .build();
    }

    // ── markAttendance ────────────────────────────────────────────────────────

    @Test
    @DisplayName("markAttendance should create new record when none exists")
    void markAttendance_shouldCreateNew_whenNoneExists() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(attendanceRepository.findByStudentIdAndDate(1L, today)).thenReturn(Optional.empty());
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> inv.getArgument(0));

        Attendance result = attendanceService.markAttendance(1L, today, Attendance.AttendanceStatus.PRESENT, null);

        assertThat(result.getStatus()).isEqualTo(Attendance.AttendanceStatus.PRESENT);
        assertThat(result.getStudent()).isEqualTo(sampleStudent);
        assertThat(result.getDate()).isEqualTo(today);
        verify(attendanceRepository).save(any(Attendance.class));
    }

    @Test
    @DisplayName("markAttendance should update existing record")
    void markAttendance_shouldUpdateExisting() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(attendanceRepository.findByStudentIdAndDate(1L, today)).thenReturn(Optional.of(sampleAttendance));
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> inv.getArgument(0));

        Attendance result = attendanceService.markAttendance(1L, today, Attendance.AttendanceStatus.LATE, "Came late");

        assertThat(result.getStatus()).isEqualTo(Attendance.AttendanceStatus.LATE);
        assertThat(result.getRemarks()).isEqualTo("Came late");
    }

    @Test
    @DisplayName("markAttendance should throw when student not found")
    void markAttendance_shouldThrow_whenStudentNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> attendanceService.markAttendance(
                99L, today, Attendance.AttendanceStatus.PRESENT, null))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── getAttendancePercentage ───────────────────────────────────────────────

    @Test
    @DisplayName("getAttendancePercentage should return correct percentage")
    void getAttendancePercentage_shouldReturnCorrectValue() {
        when(attendanceRepository.countTotalMarkedDays(1L)).thenReturn(10L);
        when(attendanceRepository.countPresentDays(1L)).thenReturn(8L);

        double result = attendanceService.getAttendancePercentage(1L);

        assertThat(result).isEqualTo(80.0);
    }

    @Test
    @DisplayName("getAttendancePercentage should return 0 when no records")
    void getAttendancePercentage_shouldReturn0_whenNoRecords() {
        when(attendanceRepository.countTotalMarkedDays(1L)).thenReturn(0L);

        double result = attendanceService.getAttendancePercentage(1L);

        assertThat(result).isEqualTo(0.0);
    }

    // ── getAttendanceSummary ──────────────────────────────────────────────────

    @Test
    @DisplayName("getAttendanceSummary should count each status correctly")
    void getAttendanceSummary_shouldCountCorrectly() {
        List<Attendance> records = List.of(
                buildAttendance(Attendance.AttendanceStatus.PRESENT),
                buildAttendance(Attendance.AttendanceStatus.PRESENT),
                buildAttendance(Attendance.AttendanceStatus.ABSENT),
                buildAttendance(Attendance.AttendanceStatus.LATE),
                buildAttendance(Attendance.AttendanceStatus.LEAVE)
        );
        when(attendanceRepository.findByStudentIdOrderByDateDesc(1L)).thenReturn(records);

        Map<String, Long> summary = attendanceService.getAttendanceSummary(1L);

        assertThat(summary.get("PRESENT")).isEqualTo(2L);
        assertThat(summary.get("ABSENT")).isEqualTo(1L);
        assertThat(summary.get("LATE")).isEqualTo(1L);
        assertThat(summary.get("LEAVE")).isEqualTo(1L);
        assertThat(summary.get("TOTAL")).isEqualTo(5L);
    }

    // ── markBulkAttendance ────────────────────────────────────────────────────

    @Test
    @DisplayName("markBulkAttendance should mark multiple students")
    void markBulkAttendance_shouldMarkMultiple() {
        when(studentRepository.findById(anyLong())).thenReturn(Optional.of(sampleStudent));
        when(attendanceRepository.findByStudentIdAndDate(anyLong(), any())).thenReturn(Optional.empty());
        when(attendanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        attendanceService.markBulkAttendance(List.of(1L, 2L, 3L), today, Attendance.AttendanceStatus.PRESENT);

        verify(attendanceRepository, times(3)).save(any(Attendance.class));
    }

    // ── helper ────────────────────────────────────────────────────────────────

    private Attendance buildAttendance(Attendance.AttendanceStatus status) {
        return Attendance.builder()
                .student(sampleStudent)
                .date(today)
                .status(status)
                .build();
    }
}
