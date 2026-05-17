package com.hostel.service.impl;

import com.hostel.entity.Attendance;
import com.hostel.entity.Student;
import com.hostel.exception.ResourceNotFoundException;
import com.hostel.repository.AttendanceRepository;
import com.hostel.repository.StudentRepository;
import com.hostel.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;

    @Override
    public Attendance markAttendance(Long studentId, LocalDate date, Attendance.AttendanceStatus status, String remarks) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Attendance attendance = attendanceRepository.findByStudentIdAndDate(studentId, date)
                .orElse(Attendance.builder().student(student).date(date).build());

        attendance.setStatus(status);
        attendance.setRemarks(remarks);
        return attendanceRepository.save(attendance);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> findByStudentId(Long studentId) {
        return attendanceRepository.findByStudentIdOrderByDateDesc(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> findByDate(LocalDate date) {
        return attendanceRepository.findByDate(date);
    }

    @Override
    @Transactional(readOnly = true)
    public double getAttendancePercentage(Long studentId) {
        long totalDays = attendanceRepository.countTotalMarkedDays(studentId);
        if (totalDays == 0) return 0.0;
        long presentDays = attendanceRepository.countPresentDays(studentId);
        return Math.round((presentDays * 100.0 / totalDays) * 10.0) / 10.0;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getAttendanceSummary(Long studentId) {
        List<Attendance> records = attendanceRepository.findByStudentIdOrderByDateDesc(studentId);
        Map<String, Long> summary = new HashMap<>();
        summary.put("PRESENT", records.stream().filter(a -> a.getStatus() == Attendance.AttendanceStatus.PRESENT).count());
        summary.put("ABSENT", records.stream().filter(a -> a.getStatus() == Attendance.AttendanceStatus.ABSENT).count());
        summary.put("LATE", records.stream().filter(a -> a.getStatus() == Attendance.AttendanceStatus.LATE).count());
        summary.put("LEAVE", records.stream().filter(a -> a.getStatus() == Attendance.AttendanceStatus.LEAVE).count());
        summary.put("TOTAL", (long) records.size());
        return summary;
    }

    @Override
    public void markBulkAttendance(List<Long> studentIds, LocalDate date, Attendance.AttendanceStatus status) {
        for (Long studentId : studentIds) {
            try {
                markAttendance(studentId, date, status, null);
            } catch (Exception e) {
                log.error("Error marking attendance for student {}: {}", studentId, e.getMessage());
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long countTodayPresent() {
        return attendanceRepository.findByDate(LocalDate.now()).stream()
                .filter(a -> a.getStatus() == Attendance.AttendanceStatus.PRESENT).count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countTodayAbsent() {
        return attendanceRepository.findByDate(LocalDate.now()).stream()
                .filter(a -> a.getStatus() == Attendance.AttendanceStatus.ABSENT).count();
    }
}
