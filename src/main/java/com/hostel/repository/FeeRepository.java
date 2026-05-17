package com.hostel.repository;

import com.hostel.entity.Fee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface FeeRepository extends JpaRepository<Fee, Long> {

    List<Fee> findByStudentId(Long studentId);
    List<Fee> findByStudentIdOrderByDueDateDesc(Long studentId);
    List<Fee> findByStatus(Fee.FeeStatus status);
    Optional<Fee> findByReceiptNumber(String receiptNumber);

    @Query("SELECT SUM(f.paidAmount) FROM Fee f WHERE f.status = 'PAID'")
    BigDecimal getTotalCollected();

    @Query("SELECT SUM(f.amount - f.paidAmount) FROM Fee f WHERE f.status IN ('PENDING', 'PARTIALLY_PAID', 'OVERDUE')")
    BigDecimal getTotalPending();

    @Query("SELECT f FROM Fee f WHERE f.student.id = :studentId AND f.status IN ('PENDING', 'PARTIALLY_PAID', 'OVERDUE')")
    List<Fee> findPendingFeesByStudent(@Param("studentId") Long studentId);

    long countByStatus(Fee.FeeStatus status);

    boolean existsByReceiptNumber(String receiptNumber);
}
