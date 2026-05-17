package com.hostel.repository;

import com.hostel.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @Query("SELECT a FROM Announcement a WHERE a.isActive = true AND " +
           "(a.targetRole = 'ALL' OR a.targetRole = :role) ORDER BY a.createdAt DESC")
    List<Announcement> findActiveByRole(String role);

    List<Announcement> findByIsActiveTrueOrderByCreatedAtDesc();
}
