package com.hostel.service.impl;

import com.hostel.entity.User;
import com.hostel.entity.Visitor;
import com.hostel.entity.Student;
import com.hostel.exception.ResourceNotFoundException;
import com.hostel.repository.StudentRepository;
import com.hostel.repository.UserRepository;
import com.hostel.repository.VisitorRepository;
import com.hostel.service.VisitorService;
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
public class VisitorServiceImpl implements VisitorService {

    private final VisitorRepository visitorRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    @Override
    public Visitor checkIn(Long studentId, String visitorName, String visitorPhone,
                           String relation, String purpose, Visitor.IdType idType, String idNumber) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        Visitor visitor = Visitor.builder()
                .student(student)
                .visitorName(visitorName)
                .visitorPhone(visitorPhone)
                .relation(relation)
                .purpose(purpose)
                .idType(idType)
                .idNumber(idNumber)
                .checkIn(LocalDateTime.now())
                .status(Visitor.VisitorStatus.PENDING)
                .build();

        log.info("Visitor {} checked in for student {}", visitorName, studentId);
        return visitorRepository.save(visitor);
    }

    @Override
    public Visitor approve(Long visitorId, Long approvedByUserId) {
        Visitor visitor = findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found: " + visitorId));
        User approvedBy = userRepository.findById(approvedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + approvedByUserId));

        visitor.setStatus(Visitor.VisitorStatus.APPROVED);
        visitor.setApprovedBy(approvedBy);
        return visitorRepository.save(visitor);
    }

    @Override
    public Visitor deny(Long visitorId) {
        Visitor visitor = findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found: " + visitorId));
        visitor.setStatus(Visitor.VisitorStatus.DENIED);
        return visitorRepository.save(visitor);
    }

    @Override
    public Visitor checkOut(Long visitorId) {
        Visitor visitor = findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found: " + visitorId));
        visitor.setCheckOut(LocalDateTime.now());
        visitor.setStatus(Visitor.VisitorStatus.CHECKED_OUT);
        log.info("Visitor {} checked out", visitor.getVisitorName());
        return visitorRepository.save(visitor);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Visitor> findById(Long id) {
        return visitorRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Visitor> findByStudentId(Long studentId) {
        return visitorRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Visitor> findAll(Pageable pageable) {
        return visitorRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public long countPending() {
        return visitorRepository.countByStatus(Visitor.VisitorStatus.PENDING);
    }
}
