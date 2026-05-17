package com.hostel.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardStatsDTO {

    // Student stats
    private long totalStudents;
    private long activeStudents;

    // Room stats
    private long totalRooms;
    private long availableRooms;
    private long occupiedRooms;
    private long maintenanceRooms;
    private long totalOccupied;

    // Complaint stats
    private long pendingComplaints;
    private long resolvedComplaints;
    private long totalComplaints;

    // Fee stats
    private BigDecimal totalCollected;
    private BigDecimal totalPending;
    private long overdueFees;

    // Attendance stats
    private long todayPresent;
    private long todayAbsent;

    // Visitor stats
    private long activeVisitors;

    // Leave stats
    private long pendingLeaves;
}
