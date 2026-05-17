package com.hostel.controller;

import com.hostel.dto.*;
import com.hostel.entity.*;
import com.hostel.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ApiController {

    private final StudentService studentService;
    private final RoomService roomService;
    private final ComplaintService complaintService;
    private final FeeService feeService;
    private final AttendanceService attendanceService;

    // ── Students ──────────────────────────────────────────────────────────────

    @GetMapping("/students")
    public ResponseEntity<List<StudentDTO>> getAllStudents() {
        List<StudentDTO> students = studentService.findAll()
                .stream().map(studentService::toDTO).toList();
        return ResponseEntity.ok(students);
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<StudentDTO> getStudent(@PathVariable Long id) {
        return studentService.findById(id)
                .map(s -> ResponseEntity.ok(studentService.toDTO(s)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/students/{id}")
    public ResponseEntity<StudentDTO> updateStudent(@PathVariable Long id,
                                                     @RequestBody StudentDTO dto) {
        Student updated = studentService.update(id, dto);
        return ResponseEntity.ok(studentService.toDTO(updated));
    }

    // ── Rooms ─────────────────────────────────────────────────────────────────

    @GetMapping("/rooms")
    public ResponseEntity<List<RoomDTO>> getAllRooms() {
        List<RoomDTO> rooms = roomService.findAll()
                .stream().map(roomService::toDTO).toList();
        return ResponseEntity.ok(rooms);
    }

    @GetMapping("/rooms/available")
    public ResponseEntity<List<RoomDTO>> getAvailableRooms() {
        List<RoomDTO> rooms = roomService.findAvailableRooms()
                .stream().map(roomService::toDTO).toList();
        return ResponseEntity.ok(rooms);
    }

    @GetMapping("/rooms/{id}")
    public ResponseEntity<RoomDTO> getRoom(@PathVariable Long id) {
        return roomService.findById(id)
                .map(r -> ResponseEntity.ok(roomService.toDTO(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/rooms")
    public ResponseEntity<RoomDTO> createRoom(@RequestBody RoomDTO dto) {
        Room room = roomService.save(dto);
        return ResponseEntity.ok(roomService.toDTO(room));
    }

    @PutMapping("/rooms/{id}")
    public ResponseEntity<RoomDTO> updateRoom(@PathVariable Long id,
                                               @RequestBody RoomDTO dto) {
        Room room = roomService.update(id, dto);
        return ResponseEntity.ok(roomService.toDTO(room));
    }

    // ── Complaints ────────────────────────────────────────────────────────────

    @GetMapping("/complaints")
    public ResponseEntity<List<ComplaintDTO>> getAllComplaints() {
        List<ComplaintDTO> complaints = complaintService.findAll(PageRequest.of(0, 100))
                .getContent().stream().map(complaintService::toDTO).toList();
        return ResponseEntity.ok(complaints);
    }

    @GetMapping("/complaints/student/{studentId}")
    public ResponseEntity<List<ComplaintDTO>> getComplaintsByStudent(@PathVariable Long studentId) {
        List<ComplaintDTO> complaints = complaintService.findByStudentId(studentId)
                .stream().map(complaintService::toDTO).toList();
        return ResponseEntity.ok(complaints);
    }

    @PostMapping("/complaints")
    public ResponseEntity<ComplaintDTO> createComplaint(@RequestBody ComplaintDTO dto,
                                                         @AuthenticationPrincipal UserDetails userDetails) {
        Student student = studentService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Complaint complaint = complaintService.raise(dto, student.getId());
        return ResponseEntity.ok(complaintService.toDTO(complaint));
    }

    @PutMapping("/complaints/{id}/status")
    public ResponseEntity<ComplaintDTO> updateComplaintStatus(@PathVariable Long id,
                                                               @RequestBody Map<String, String> body) {
        Complaint.ComplaintStatus status = Complaint.ComplaintStatus.valueOf(body.get("status"));
        String remark = body.get("adminRemark");
        Complaint complaint = complaintService.updateStatus(id, status, remark);
        return ResponseEntity.ok(complaintService.toDTO(complaint));
    }

    // ── Attendance ────────────────────────────────────────────────────────────

    @GetMapping("/attendance/student/{studentId}")
    public ResponseEntity<Map<String, Object>> getStudentAttendance(@PathVariable Long studentId) {
        double pct = attendanceService.getAttendancePercentage(studentId);
        Map<String, Long> summary = attendanceService.getAttendanceSummary(studentId);
        return ResponseEntity.ok(Map.of(
                "percentage", pct,
                "summary", summary,
                "records", attendanceService.findByStudentId(studentId)
        ));
    }

    @PostMapping("/attendance")
    public ResponseEntity<String> markAttendance(@RequestBody Map<String, String> body) {
        Long studentId = Long.parseLong(body.get("studentId"));
        LocalDate date = LocalDate.parse(body.get("date"));
        Attendance.AttendanceStatus status = Attendance.AttendanceStatus.valueOf(body.get("status"));
        String remarks = body.get("remarks");
        attendanceService.markAttendance(studentId, date, status, remarks);
        return ResponseEntity.ok("Attendance marked successfully");
    }

    // ── Fees ──────────────────────────────────────────────────────────────────

    @GetMapping("/fees/student/{studentId}")
    public ResponseEntity<List<FeeDTO>> getStudentFees(@PathVariable Long studentId) {
        List<FeeDTO> fees = feeService.findByStudentId(studentId)
                .stream().map(feeService::toDTO).toList();
        return ResponseEntity.ok(fees);
    }

    @PostMapping("/fees")
    public ResponseEntity<FeeDTO> createFee(@RequestBody FeeDTO dto) {
        Fee fee = feeService.create(dto);
        return ResponseEntity.ok(feeService.toDTO(fee));
    }

    @PostMapping("/fees/{id}/pay")
    public ResponseEntity<FeeDTO> recordPayment(@PathVariable Long id,
                                                 @RequestBody Map<String, String> body) {
        BigDecimal amount = new BigDecimal(body.get("amount"));
        Fee.PaymentMode mode = Fee.PaymentMode.valueOf(body.get("paymentMode"));
        Fee fee = feeService.recordPayment(id, amount, mode);
        return ResponseEntity.ok(feeService.toDTO(fee));
    }

    // ── Dashboard Stats ───────────────────────────────────────────────────────

    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> dashboardStats() {
        return ResponseEntity.ok(Map.of(
                "totalStudents", studentService.findAll().size(),
                "totalRooms", roomService.findAll().size(),
                "availableRooms", roomService.countAvailable(),
                "pendingComplaints", complaintService.countPending(),
                "totalCollected", feeService.getTotalCollected(),
                "totalPending", feeService.getTotalPending()
        ));
    }
}
