package com.txt.room_rental_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private Long id;
    private Long contractId;
    private String contractCode;
    private String roomNumber;
    private String tenantName;
    private String paymentCode;
    private LocalDate paymentMonth;
    private BigDecimal roomRent;
    private BigDecimal electricityAmount;
    private BigDecimal waterAmount;
    private BigDecimal electricityCost;
    private BigDecimal waterCost;
    private BigDecimal internetFee;
    private BigDecimal cleaningFee;
    private BigDecimal otherFee;
    private BigDecimal totalAmount;
    private String status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
