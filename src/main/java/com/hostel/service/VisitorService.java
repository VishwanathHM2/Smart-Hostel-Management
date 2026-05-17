package com.hostel.service;

import com.hostel.entity.Visitor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface VisitorService {
    Visitor checkIn(Long studentId, String visitorName, String visitorPhone,
                    String relation, String purpose, Visitor.IdType idType, String idNumber);
    Visitor approve(Long visitorId, Long approvedByUserId);
    Visitor deny(Long visitorId);
    Visitor checkOut(Long visitorId);
    Optional<Visitor> findById(Long id);
    List<Visitor> findByStudentId(Long studentId);
    Page<Visitor> findAll(Pageable pageable);
    long countPending();
}
