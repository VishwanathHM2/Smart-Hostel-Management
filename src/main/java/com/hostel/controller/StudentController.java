package com.hostel.controller;

import com.hostel.dto.ComplaintDTO;
import com.hostel.entity.*;
import com.hostel.repository.AnnouncementRepository;
import com.hostel.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final ComplaintService complaintService;
    private final FeeService feeService;
    private final AttendanceService attendanceService;
    private final AnnouncementRepository announcementRepository;

    private Student getCurrentStudent(UserDetails userDetails) {
        return studentService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Student profile not found"));
    }

    // ========== DASHBOARD ==========

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Student student = getCurrentStudent(userDetails);
        double attendancePct = attendanceService.getAttendancePercentage(student.getId());
        Map<String, Long> attendanceSummary = attendanceService.getAttendanceSummary(student.getId());
        long pendingFees = feeService.findPendingByStudent(student.getId()).size();
        long pendingComplaints = complaintService.findByStudentId(student.getId())
                .stream().filter(c -> c.getStatus() == Complaint.ComplaintStatus.PENDING).count();

        model.addAttribute("student", student);
        model.addAttribute("attendancePct", attendancePct);
        model.addAttribute("attendanceSummary", attendanceSummary);
        model.addAttribute("pendingFees", pendingFees);
        model.addAttribute("pendingComplaints", pendingComplaints);
        model.addAttribute("recentComplaints", complaintService.findByStudentId(student.getId()).stream().limit(3).toList());
        model.addAttribute("announcements", announcementRepository.findActiveByRole("STUDENT"));
        return "student/dashboard";
    }

    // ========== PROFILE ==========

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("student", getCurrentStudent(userDetails));
        return "student/profile";
    }

    // ========== COMPLAINTS ==========

    @GetMapping("/complaints")
    public String complaints(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Student student = getCurrentStudent(userDetails);
        model.addAttribute("complaints", complaintService.findByStudentId(student.getId()));
        model.addAttribute("complaintDTO", new ComplaintDTO());
        model.addAttribute("categories", Complaint.ComplaintCategory.values());
        model.addAttribute("priorities", Complaint.Priority.values());
        return "student/complaints";
    }

    @PostMapping("/complaints/raise")
    public String raiseComplaint(@AuthenticationPrincipal UserDetails userDetails,
                                 @ModelAttribute ComplaintDTO dto,
                                 RedirectAttributes ra) {
        try {
            Student student = getCurrentStudent(userDetails);
            complaintService.raise(dto, student.getId());
            ra.addFlashAttribute("successMessage", "Complaint raised successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/student/complaints";
    }

    // ========== FEES ==========

    @GetMapping("/fees")
    public String fees(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Student student = getCurrentStudent(userDetails);
        model.addAttribute("fees", feeService.findByStudentId(student.getId()));
        model.addAttribute("pendingFees", feeService.findPendingByStudent(student.getId()));
        return "student/fees";
    }

    // ========== ATTENDANCE ==========

    @GetMapping("/attendance")
    public String attendance(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Student student = getCurrentStudent(userDetails);
        model.addAttribute("attendanceRecords", attendanceService.findByStudentId(student.getId()));
        model.addAttribute("attendancePct", attendanceService.getAttendancePercentage(student.getId()));
        model.addAttribute("summary", attendanceService.getAttendanceSummary(student.getId()));
        return "student/attendance";
    }
}
