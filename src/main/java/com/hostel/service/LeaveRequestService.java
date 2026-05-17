package com.hostel.service;

import com.hostel.entity.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LeaveRequestService {
    LeaveRequest apply(Long studentId, LocalDate fromDate, LocalDate toDate,
                       String reason, String destination, String contactDuringLeave);
    LeaveRequest approve(Long leaveId, Long reviewedByUserId, String remark);
    LeaveRequest reject(Long leaveId, Long reviewedByUserId, String remark);
    Optional<LeaveRequest> findById(Long id);
    List<LeaveRequest> findByStudentId(Long studentId);
    Page<LeaveRequest> findAll(Pageable pageable);
    long countPending();
}
