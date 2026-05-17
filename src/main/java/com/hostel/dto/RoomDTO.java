package com.hostel.dto;

import com.hostel.entity.Room;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoomDTO {

    private Long id;

    @NotBlank(message = "Room number is required")
    private String roomNumber;

    @Min(value = 1, message = "Floor must be at least 1")
    private int floor;

    @NotNull(message = "Room type is required")
    private Room.RoomType roomType;

    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 20, message = "Capacity cannot exceed 20")
    private int capacity;

    private int occupied;

    @DecimalMin(value = "0.0", message = "Fee cannot be negative")
    @NotNull(message = "Monthly fee is required")
    private BigDecimal monthlyFee;

    private Room.RoomStatus status;
    private String amenities;
    private int availableSlots;
}
