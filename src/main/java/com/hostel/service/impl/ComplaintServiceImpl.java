package com.hostel.service.impl;

import com.hostel.dto.ComplaintDTO;
import com.hostel.entity.Complaint;
import com.hostel.entity.Student;
import com.hostel.exception.ResourceNotFoundException;
import com.hostel.repository.ComplaintRepository;
import com.hostel.repository.StudentRepository;
import com.hostel.service.ComplaintService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final StudentRepository studentRepository;

    @Override
    public Complaint raise(ComplaintDTO dto, Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Complaint complaint = Complaint.builder()
                .student(student)
                .category(dto.getCategory())
                .subject(dto.getSubject())
                .description(dto.getDescription())
                .priority(dto.getPriority() != null ? dto.getPriority() : Complaint.Priority.MEDIUM)
                .status(Complaint.ComplaintStatus.PENDING)
                .build();
        return complaintRepository.save(complaint);
    }

    @Override
    public Complaint updateStatus(Long id, Complaint.ComplaintStatus status, String adminRemark) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        complaint.setStatus(status);
        complaint.setAdminRemark(adminRemark);
        if (status == Complaint.ComplaintStatus.RESOLVED) {
            complaint.setResolvedAt(LocalDateTime.now());
        }
        return complaintRepository.save(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Complaint> findById(Long id) {
        return complaintRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Complaint> findAll(Pageable pageable) {
        return complaintRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Complaint> findByStudentId(Long studentId) {
        return complaintRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countPending() {
        return complaintRepository.countByStatus(Complaint.ComplaintStatus.PENDING);
    }

    @Override
    public ComplaintDTO toDTO(Complaint c) {
        return ComplaintDTO.builder()
                .id(c.getId())
                .studentId(c.getStudent().getId())
                .studentName(c.getStudent().getFullName())
                .studentRoom(c.getStudent().getRoom() != null ? c.getStudent().getRoom().getRoomNumber() : "N/A")
                .category(c.getCategory())
                .subject(c.getSubject())
                .description(c.getDescription())
                .status(c.getStatus())
                .priority(c.getPriority())
                .adminRemark(c.getAdminRemark())
                .createdAt(c.getCreatedAt())
                .resolvedAt(c.getResolvedAt())
                .build();
    }
}
