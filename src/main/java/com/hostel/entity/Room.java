package com.hostel.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "rooms")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "room_number", unique = true, nullable = false, length = 10)
    private String roomNumber;

    @Min(1)
    @Column(nullable = false)
    private int floor = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "room_type", nullable = false)
    private RoomType roomType = RoomType.DOUBLE;

    @Min(1) @Max(20)
    @Column(nullable = false)
    private int capacity = 2;

    @Min(0)
    @Column(nullable = false)
    private int occupied = 0;

    @DecimalMin("0.0")
    @Column(name = "monthly_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyFee = BigDecimal.valueOf(5000);

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomStatus status = RoomStatus.AVAILABLE;

    @Column(columnDefinition = "TEXT")
    private String amenities;

    @OneToMany(mappedBy = "room", fetch = FetchType.LAZY)
    private List<Student> students;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public int getAvailableSlots() {
        return capacity - occupied;
    }

    public boolean isAvailable() {
        return status == RoomStatus.AVAILABLE && occupied < capacity;
    }

    public enum RoomType {
        SINGLE, DOUBLE, TRIPLE, DORMITORY
    }

    public enum RoomStatus {
        AVAILABLE, FULL, MAINTENANCE, RESERVED
    }
}
