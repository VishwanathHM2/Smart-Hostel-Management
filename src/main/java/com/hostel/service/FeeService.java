package com.hostel.service;

import com.hostel.dto.FeeDTO;
import com.hostel.entity.Fee;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface FeeService {
    Fee create(FeeDTO dto);
    Fee recordPayment(Long feeId, BigDecimal amount, Fee.PaymentMode paymentMode);
    Optional<Fee> findById(Long id);
    List<Fee> findByStudentId(Long studentId);
    List<Fee> findPendingByStudent(Long studentId);
    BigDecimal getTotalCollected();
    BigDecimal getTotalPending();
    long countOverdue();
    FeeDTO toDTO(Fee fee);
}
