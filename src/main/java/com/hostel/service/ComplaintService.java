package com.hostel.service;

import com.hostel.dto.ComplaintDTO;
import com.hostel.entity.Complaint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ComplaintService {
    Complaint raise(ComplaintDTO dto, Long studentId);
    Complaint updateStatus(Long id, Complaint.ComplaintStatus status, String adminRemark);
    Optional<Complaint> findById(Long id);
    Page<Complaint> findAll(Pageable pageable);
    List<Complaint> findByStudentId(Long studentId);
    long countPending();
    ComplaintDTO toDTO(Complaint complaint);
}
