package com.txt.room_rental_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PaymentRequest {
    private Long contractId;

    @NotBlank(message = "Mã thanh toán không được để trống")
    private String paymentCode;

    private LocalDate paymentMonth;
    private Double roomRent;
    private Double electricityAmount;
    private Double waterAmount;
    private Double electricityCost;
    private Double waterCost;
    private Double internetFee;
    private Double cleaningFee;
    private Double otherFee;
    private String status; // PENDING, PARTIAL, PAID, OVERDUE
    private String notes;
}
