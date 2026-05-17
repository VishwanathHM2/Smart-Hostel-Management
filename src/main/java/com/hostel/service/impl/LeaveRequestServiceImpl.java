package com.hostel.service.impl;

import com.hostel.entity.LeaveRequest;
import com.hostel.entity.Student;
import com.hostel.entity.User;
import com.hostel.exception.ResourceNotFoundException;
import com.hostel.repository.LeaveRequestRepository;
import com.hostel.repository.StudentRepository;
import com.hostel.repository.UserRepository;
import com.hostel.service.LeaveRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class LeaveRequestServiceImpl implements LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    @Override
    public LeaveRequest apply(Long studentId, LocalDate fromDate, LocalDate toDate,
                              String reason, String destination, String contactDuringLeave) {
        if (toDate.isBefore(fromDate)) {
            throw new IllegalArgumentException("To date cannot be before from date");
        }
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        LeaveRequest leave = LeaveRequest.builder()
                .student(student)
                .fromDate(fromDate)
                .toDate(toDate)
                .reason(reason)
                .destination(destination)
                .contactDuringLeave(contactDuringLeave)
                .status(LeaveRequest.LeaveStatus.PENDING)
                .build();

        log.info("Leave request applied by student {}: {} to {}", studentId, fromDate, toDate);
        return leaveRequestRepository.save(leave);
    }

    @Override
    public LeaveRequest approve(Long leaveId, Long reviewedByUserId, String remark) {
        LeaveRequest leave = getLeave(leaveId);
        User reviewer = getUser(reviewedByUserId);
        leave.setStatus(LeaveRequest.LeaveStatus.APPROVED);
        leave.setAdminRemark(remark);
        leave.setReviewedBy(reviewer);
        leave.setReviewedAt(LocalDateTime.now());
        return leaveRequestRepository.save(leave);
    }

    @Override
    public LeaveRequest reject(Long leaveId, Long reviewedByUserId, String remark) {
        LeaveRequest leave = getLeave(leaveId);
        User reviewer = getUser(reviewedByUserId);
        leave.setStatus(LeaveRequest.LeaveStatus.REJECTED);
        leave.setAdminRemark(remark);
        leave.setReviewedBy(reviewer);
        leave.setReviewedAt(LocalDateTime.now());
        return leaveRequestRepository.save(leave);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LeaveRequest> findById(Long id) {
        return leaveRequestRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveRequest> findByStudentId(Long studentId) {
        return leaveRequestRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeaveRequest> findAll(Pageable pageable) {
        return leaveRequestRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public long countPending() {
        return leaveRequestRepository.countByStatus(LeaveRequest.LeaveStatus.PENDING);
    }

    private LeaveRequest getLeave(Long id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + id));
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }
}
