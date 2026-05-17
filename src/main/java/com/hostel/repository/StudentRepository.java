package com.hostel.repository;

import com.hostel.entity.Student;
import com.hostel.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUser(User user);
    Optional<Student> findByStudentId(String studentId);
    Optional<Student> findByEmail(String email);

    boolean existsByStudentId(String studentId);
    boolean existsByEmail(String email);

    List<Student> findByStatus(Student.StudentStatus status);

    @Query("SELECT s FROM Student s WHERE s.status = 'ACTIVE' AND " +
           "(LOWER(s.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(s.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(s.studentId) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Student> searchStudents(@Param("query") String query, Pageable pageable);

    @Query("SELECT s FROM Student s WHERE s.status = 'ACTIVE'")
    Page<Student> findAllActive(Pageable pageable);

    List<Student> findByRoomId(Long roomId);

    long countByStatus(Student.StudentStatus status);

    @Query("SELECT s FROM Student s WHERE s.room IS NULL AND s.status = 'ACTIVE'")
    List<Student> findStudentsWithoutRoom();
}
