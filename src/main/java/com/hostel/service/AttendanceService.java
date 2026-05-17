package com.hostel.service;

import com.hostel.entity.Attendance;
import com.hostel.entity.Student;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AttendanceService {
    Attendance markAttendance(Long studentId, LocalDate date, Attendance.AttendanceStatus status, String remarks);
    List<Attendance> findByStudentId(Long studentId);
    List<Attendance> findByDate(LocalDate date);
    double getAttendancePercentage(Long studentId);
    Map<String, Long> getAttendanceSummary(Long studentId);
    void markBulkAttendance(List<Long> studentIds, LocalDate date, Attendance.AttendanceStatus status);
    long countTodayPresent();
    long countTodayAbsent();
}
