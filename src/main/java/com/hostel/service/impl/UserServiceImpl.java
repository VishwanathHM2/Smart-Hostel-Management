package com.hostel.service.impl;

import com.hostel.dto.RegisterDTO;
import com.hostel.entity.Student;
import com.hostel.entity.User;
import com.hostel.exception.DuplicateResourceException;
import com.hostel.repository.StudentRepository;
import com.hostel.repository.UserRepository;
import com.hostel.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User registerStudent(RegisterDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new DuplicateResourceException("Username already taken: " + dto.getUsername());
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + dto.getEmail());
        }
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(User.Role.STUDENT)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        String studentId = generateStudentId();
        Student student = Student.builder()
                .user(user)
                .studentId(studentId)
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .gender(dto.getGender() != null ? Student.Gender.valueOf(dto.getGender()) : Student.Gender.OTHER)
                .course(dto.getCourse())
                .college(dto.getCollege())
                .admissionDate(LocalDate.now())
                .status(Student.StudentStatus.ACTIVE)
                .build();
        studentRepository.save(student);

        log.info("New student registered: {} ({})", dto.getUsername(), studentId);
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public void updatePassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    public void toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
    }

    private String generateStudentId() {
        int year = LocalDate.now().getYear();
        String unique = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        String id = "STU-" + year + "-" + unique;
        while (studentRepository.existsByStudentId(id)) {
            unique = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            id = "STU-" + year + "-" + unique;
        }
        return id;
    }
}
