package com.hostel.service;

import com.hostel.dto.StudentDTO;
import com.hostel.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface StudentService {
    Student save(StudentDTO dto);
    Student update(Long id, StudentDTO dto);
    Optional<Student> findById(Long id);
    Optional<Student> findByUsername(String username);
    Page<Student> findAll(Pageable pageable);
    Page<Student> search(String query, Pageable pageable);
    void allocateRoom(Long studentId, Long roomId);
    void vacateRoom(Long studentId);
    void delete(Long id);
    StudentDTO toDTO(Student student);
    List<Student> findAll();
}
