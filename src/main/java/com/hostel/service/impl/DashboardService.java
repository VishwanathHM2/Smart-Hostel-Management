package com.hostel.service.impl;

import com.hostel.dto.DashboardStatsDTO;
import com.hostel.entity.Student;
import com.hostel.entity.Visitor;
import com.hostel.repository.*;
import com.hostel.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final StudentRepository studentRepository;
    private final RoomRepository roomRepository;
    private final ComplaintRepository complaintRepository;
    private final FeeRepository feeRepository;
    private final VisitorRepository visitorRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final AttendanceService attendanceService;

    public DashboardStatsDTO getAdminStats() {
        return DashboardStatsDTO.builder()
                .totalStudents(studentRepository.count())
                .activeStudents(studentRepository.countByStatus(Student.StudentStatus.ACTIVE))
                .totalRooms(roomRepository.count())
                .availableRooms(roomRepository.countAvailableRooms())
                .occupiedRooms(roomRepository.countOccupiedRooms())
                .totalOccupied(roomRepository.getTotalOccupied())
                .pendingComplaints(complaintRepository.countByStatus(com.hostel.entity.Complaint.ComplaintStatus.PENDING))
                .resolvedComplaints(complaintRepository.countByStatus(com.hostel.entity.Complaint.ComplaintStatus.RESOLVED))
                .totalComplaints(complaintRepository.count())
                .totalCollected(feeRepository.getTotalCollected())
                .totalPending(feeRepository.getTotalPending())
                .overdueFees(feeRepository.countByStatus(com.hostel.entity.Fee.FeeStatus.OVERDUE))
                .todayPresent(attendanceService.countTodayPresent())
                .todayAbsent(attendanceService.countTodayAbsent())
                .activeVisitors(visitorRepository.countByStatus(Visitor.VisitorStatus.APPROVED))
                .pendingLeaves(leaveRequestRepository.countByStatus(com.hostel.entity.LeaveRequest.LeaveStatus.PENDING))
                .build();
    }
}
