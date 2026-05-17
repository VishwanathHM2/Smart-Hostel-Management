package com.hostel.dto;

import com.hostel.entity.Complaint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ComplaintDTO {

    private Long id;
    private Long studentId;
    private String studentName;
    private String studentRoom;

    @NotNull(message = "Category is required")
    private Complaint.ComplaintCategory category;

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Description is required")
    private String description;

    private Complaint.ComplaintStatus status;
    private Complaint.Priority priority;
    private String adminRemark;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
}
