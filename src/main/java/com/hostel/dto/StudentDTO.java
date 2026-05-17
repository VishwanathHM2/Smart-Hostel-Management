package com.hostel.dto;

import com.hostel.entity.Student;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentDTO {

    private Long id;
    private String studentId;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    private LocalDate dateOfBirth;

    @NotNull(message = "Gender is required")
    private Student.Gender gender;

    @NotBlank(message = "Phone is required")
    private String phone;

    @Email(message = "Invalid email")
    @NotBlank(message = "Email is required")
    private String email;

    private String address;
    private String parentName;
    private String parentPhone;
    private String emergencyContact;
    private String bloodGroup;
    private String course;
    private String college;
    private Integer yearOfStudy;
    private Long roomId;
    private String roomNumber;
    private LocalDate admissionDate;
    private Student.StudentStatus status;
}
