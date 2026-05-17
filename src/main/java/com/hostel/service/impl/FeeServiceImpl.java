package com.hostel.service.impl;

import com.hostel.dto.FeeDTO;
import com.hostel.entity.Fee;
import com.hostel.entity.Student;
import com.hostel.exception.ResourceNotFoundException;
import com.hostel.repository.FeeRepository;
import com.hostel.repository.StudentRepository;
import com.hostel.service.FeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class FeeServiceImpl implements FeeService {

    private final FeeRepository feeRepository;
    private final StudentRepository studentRepository;

    @Override
    public Fee create(FeeDTO dto) {
        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Fee fee = Fee.builder()
                .student(student)
                .feeType(dto.getFeeType())
                .amount(dto.getAmount())
                .paidAmount(BigDecimal.ZERO)
                .dueDate(dto.getDueDate())
                .status(Fee.FeeStatus.PENDING)
                .monthYear(dto.getMonthYear())
                .remarks(dto.getRemarks())
                .build();
        return feeRepository.save(fee);
    }

    @Override
    public Fee recordPayment(Long feeId, BigDecimal amount, Fee.PaymentMode paymentMode) {
        Fee fee = feeRepository.findById(feeId)
                .orElseThrow(() -> new ResourceNotFoundException("Fee record not found"));

        BigDecimal newPaidAmount = fee.getPaidAmount().add(amount);
        fee.setPaidAmount(newPaidAmount);
        fee.setPaymentMode(paymentMode);
        fee.setPaidDate(LocalDate.now());

        if (newPaidAmount.compareTo(fee.getAmount()) >= 0) {
            fee.setStatus(Fee.FeeStatus.PAID);
            fee.setReceiptNumber(generateReceiptNumber());
        } else {
            fee.setStatus(Fee.FeeStatus.PARTIALLY_PAID);
        }
        return feeRepository.save(fee);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Fee> findById(Long id) {
        return feeRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Fee> findByStudentId(Long studentId) {
        return feeRepository.findByStudentIdOrderByDueDateDesc(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Fee> findPendingByStudent(Long studentId) {
        return feeRepository.findPendingFeesByStudent(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalCollected() {
        BigDecimal total = feeRepository.getTotalCollected();
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalPending() {
        BigDecimal total = feeRepository.getTotalPending();
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public long countOverdue() {
        return feeRepository.countByStatus(Fee.FeeStatus.OVERDUE);
    }

    @Override
    public FeeDTO toDTO(Fee fee) {
        return FeeDTO.builder()
                .id(fee.getId())
                .studentId(fee.getStudent().getId())
                .studentName(fee.getStudent().getFullName())
                .studentRoom(fee.getStudent().getRoom() != null ? fee.getStudent().getRoom().getRoomNumber() : "N/A")
                .feeType(fee.getFeeType())
                .amount(fee.getAmount())
                .paidAmount(fee.getPaidAmount())
                .dueDate(fee.getDueDate())
                .paidDate(fee.getPaidDate())
                .status(fee.getStatus())
                .monthYear(fee.getMonthYear())
                .receiptNumber(fee.getReceiptNumber())
                .paymentMode(fee.getPaymentMode())
                .remarks(fee.getRemarks())
                .balanceAmount(fee.getBalanceAmount())
                .createdAt(fee.getCreatedAt())
                .build();
    }

    private String generateReceiptNumber() {
        String receipt = "RCP-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        while (feeRepository.existsByReceiptNumber(receipt)) {
            receipt = "RCP-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }
        return receipt;
    }
}
