package com.hostel.repository;

import com.hostel.entity.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<LeaveRequest> findByStatus(LeaveRequest.LeaveStatus status);
    Page<LeaveRequest> findAllByOrderByCreatedAtDesc(Pageable pageable);
    long countByStatus(LeaveRequest.LeaveStatus status);
}
