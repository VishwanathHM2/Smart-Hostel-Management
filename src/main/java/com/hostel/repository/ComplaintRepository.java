package com.hostel.repository;

import com.hostel.entity.Complaint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByStudentId(Long studentId);
    List<Complaint> findByStatus(Complaint.ComplaintStatus status);
    List<Complaint> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    Page<Complaint> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<Complaint> findByStatus(Complaint.ComplaintStatus status, Pageable pageable);

    long countByStatus(Complaint.ComplaintStatus status);

    @Query("SELECT c FROM Complaint c WHERE c.student.id = :studentId ORDER BY c.createdAt DESC")
    Page<Complaint> findByStudentIdPaged(Long studentId, Pageable pageable);
}
