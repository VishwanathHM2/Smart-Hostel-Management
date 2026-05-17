package com.hostel.controller;

import com.hostel.dto.DashboardStatsDTO;
import com.hostel.dto.StudentDTO;
import com.hostel.entity.*;
import com.hostel.repository.AnnouncementRepository;
import com.hostel.service.*;
import com.hostel.service.impl.DashboardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final DashboardService dashboardService;
    private final StudentService studentService;
    private final RoomService roomService;
    private final ComplaintService complaintService;
    private final FeeService feeService;
    private final AttendanceService attendanceService;
    private final AnnouncementRepository announcementRepository;

    // ========== DASHBOARD ==========

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        DashboardStatsDTO stats = dashboardService.getAdminStats();
        model.addAttribute("stats", stats);
        model.addAttribute("announcements", announcementRepository.findByIsActiveTrueOrderByCreatedAtDesc());
        model.addAttribute("recentComplaints", complaintService.findAll(PageRequest.of(0, 5)).getContent());
        return "admin/dashboard";
    }

    // ========== STUDENT MANAGEMENT ==========

    @GetMapping("/students")
    public String students(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "") String search,
                           Model model) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("firstName"));
        Page<Student> studentPage = search.isEmpty()
                ? studentService.findAll(pageable)
                : studentService.search(search, pageable);
        model.addAttribute("students", studentPage);
        model.addAttribute("search", search);
        model.addAttribute("currentPage", page);
        return "admin/students";
    }

    @GetMapping("/students/add")
    public String addStudentForm(Model model) {
        model.addAttribute("studentDTO", new StudentDTO());
        model.addAttribute("rooms", roomService.findAvailableRooms());
        return "admin/student-form";
    }

    @PostMapping("/students/add")
    public String addStudent(@Valid @ModelAttribute StudentDTO dto,
                             BindingResult result,
                             RedirectAttributes ra, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("rooms", roomService.findAvailableRooms());
            return "admin/student-form";
        }
        try {
            Student student = studentService.save(dto);
            if (dto.getRoomId() != null) {
                studentService.allocateRoom(student.getId(), dto.getRoomId());
            }
            ra.addFlashAttribute("successMessage", "Student added successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/students";
    }

    @GetMapping("/students/{id}/edit")
    public String editStudentForm(@PathVariable Long id, Model model) {
        Student student = studentService.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        model.addAttribute("studentDTO", studentService.toDTO(student));
        model.addAttribute("rooms", roomService.findAll());
        return "admin/student-form";
    }

    @PostMapping("/students/{id}/edit")
    public String editStudent(@PathVariable Long id,
                              @Valid @ModelAttribute StudentDTO dto,
                              BindingResult result,
                              RedirectAttributes ra, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("rooms", roomService.findAll());
            return "admin/student-form";
        }
        try {
            studentService.update(id, dto);
            ra.addFlashAttribute("successMessage", "Student updated successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/students";
    }

    @PostMapping("/students/{id}/delete")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes ra) {
        try {
            studentService.delete(id);
            ra.addFlashAttribute("successMessage", "Student checked out successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/students";
    }

    @PostMapping("/students/{studentId}/allocate-room/{roomId}")
    public String allocateRoom(@PathVariable Long studentId, @PathVariable Long roomId, RedirectAttributes ra) {
        try {
            studentService.allocateRoom(studentId, roomId);
            ra.addFlashAttribute("successMessage", "Room allocated successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/students";
    }

    // ========== ROOM MANAGEMENT ==========

    @GetMapping("/rooms")
    public String rooms(Model model) {
        model.addAttribute("rooms", roomService.findAll());
        return "admin/rooms";
    }

    @GetMapping("/rooms/add")
    public String addRoomForm(Model model) {
        model.addAttribute("roomDTO", new com.hostel.dto.RoomDTO());
        model.addAttribute("roomTypes", Room.RoomType.values());
        return "admin/room-form";
    }

    @PostMapping("/rooms/add")
    public String addRoom(@Valid @ModelAttribute com.hostel.dto.RoomDTO dto,
                          BindingResult result,
                          RedirectAttributes ra, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("roomTypes", Room.RoomType.values());
            return "admin/room-form";
        }
        try {
            roomService.save(dto);
            ra.addFlashAttribute("successMessage", "Room added successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/rooms";
    }

    @GetMapping("/rooms/{id}/edit")
    public String editRoomForm(@PathVariable Long id, Model model) {
        Room room = roomService.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found"));
        model.addAttribute("roomDTO", roomService.toDTO(room));
        model.addAttribute("roomTypes", Room.RoomType.values());
        model.addAttribute("roomStatuses", Room.RoomStatus.values());
        model.addAttribute("students", studentService.findAll());
        return "admin/room-form";
    }

    @PostMapping("/rooms/{id}/edit")
    public String editRoom(@PathVariable Long id,
                           @Valid @ModelAttribute com.hostel.dto.RoomDTO dto,
                           BindingResult result,
                           RedirectAttributes ra, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("roomTypes", Room.RoomType.values());
            model.addAttribute("roomStatuses", Room.RoomStatus.values());
            return "admin/room-form";
        }
        try {
            roomService.update(id, dto);
            ra.addFlashAttribute("successMessage", "Room updated successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/rooms";
    }

    @PostMapping("/rooms/{id}/delete")
    public String deleteRoom(@PathVariable Long id, RedirectAttributes ra) {
        try {
            roomService.delete(id);
            ra.addFlashAttribute("successMessage", "Room deleted successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/rooms";
    }

    // ========== COMPLAINT MANAGEMENT ==========

    @GetMapping("/complaints")
    public String complaints(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("createdAt").descending());
        model.addAttribute("complaints", complaintService.findAll(pageable));
        model.addAttribute("currentPage", page);
        return "admin/complaints";
    }

    @GetMapping("/complaints/{id}")
    public String viewComplaint(@PathVariable Long id, Model model) {
        Complaint complaint = complaintService.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
        model.addAttribute("complaint", complaintService.toDTO(complaint));
        model.addAttribute("statuses", Complaint.ComplaintStatus.values());
        return "admin/complaint-detail";
    }

    @PostMapping("/complaints/{id}/update")
    public String updateComplaint(@PathVariable Long id,
                                  @RequestParam Complaint.ComplaintStatus status,
                                  @RequestParam(required = false) String adminRemark,
                                  RedirectAttributes ra) {
        try {
            complaintService.updateStatus(id, status, adminRemark);
            ra.addFlashAttribute("successMessage", "Complaint status updated!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/complaints";
    }

    // ========== ATTENDANCE MANAGEMENT ==========

    @GetMapping("/attendance")
    public String attendance(@RequestParam(defaultValue = "") String date, Model model) {
        LocalDate selectedDate = date.isEmpty() ? LocalDate.now() : LocalDate.parse(date);
        List<Student> students = studentService.findAll()
                .stream().filter(s -> s.getStatus() == Student.StudentStatus.ACTIVE).toList();
        List<Attendance> records = attendanceService.findByDate(selectedDate);
        model.addAttribute("students", students);
        model.addAttribute("attendanceRecords", records);
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("statuses", Attendance.AttendanceStatus.values());
        return "admin/attendance";
    }

    @PostMapping("/attendance/mark")
    public String markAttendance(@RequestParam Long studentId,
                                 @RequestParam String date,
                                 @RequestParam Attendance.AttendanceStatus status,
                                 @RequestParam(required = false) String remarks,
                                 RedirectAttributes ra) {
        try {
            attendanceService.markAttendance(studentId, LocalDate.parse(date), status, remarks);
            ra.addFlashAttribute("successMessage", "Attendance marked!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/attendance?date=" + date;
    }

    // ========== FEE MANAGEMENT ==========

    @GetMapping("/fees")
    public String fees(Model model) {
        model.addAttribute("fees", feeService.findByStudentId(0L));
        model.addAttribute("students", studentService.findAll());
        model.addAttribute("totalCollected", feeService.getTotalCollected());
        model.addAttribute("totalPending", feeService.getTotalPending());
        model.addAttribute("allFees", feeService.findByStudentId(0L));
        return "admin/fees";
    }

    @GetMapping("/fees/student/{studentId}")
    public String studentFees(@PathVariable Long studentId, Model model) {
        Student student = studentService.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        model.addAttribute("student", studentService.toDTO(student));
        model.addAttribute("fees", feeService.findByStudentId(studentId));
        model.addAttribute("pendingFees", feeService.findPendingByStudent(studentId));
        return "admin/student-fees";
    }

    // ========== ANNOUNCEMENTS ==========

    @GetMapping("/announcements")
    public String announcements(Model model) {
        model.addAttribute("announcements", announcementRepository.findByIsActiveTrueOrderByCreatedAtDesc());
        model.addAttribute("newAnnouncement", new Announcement());
        return "admin/announcements";
    }
}
