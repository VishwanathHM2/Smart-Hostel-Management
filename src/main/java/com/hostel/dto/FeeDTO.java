package com.hostel.dto;

import com.hostel.entity.Fee;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FeeDTO {

    private Long id;
    private Long studentId;
    private String studentName;
    private String studentRoom;

    @NotNull(message = "Fee type is required")
    private Fee.FeeType feeType;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    private BigDecimal paidAmount;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;

    private LocalDate paidDate;
    private Fee.FeeStatus status;
    private String monthYear;
    private String receiptNumber;
    private Fee.PaymentMode paymentMode;
    private String remarks;
    private BigDecimal balanceAmount;
    private LocalDateTime createdAt;
}
