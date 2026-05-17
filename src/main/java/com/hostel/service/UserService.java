package com.hostel.service;

import com.hostel.dto.RegisterDTO;
import com.hostel.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User registerStudent(RegisterDTO dto);
    Optional<User> findByUsername(String username);
    Optional<User> findById(Long id);
    List<User> findAll();
    void updatePassword(Long userId, String newPassword);
    void toggleUserStatus(Long userId);
}
