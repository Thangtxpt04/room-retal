package com.txt.room_rental_management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments",
        indexes = @Index(name = "idx_contract_month", columnList = "contract_id, payment_month"))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    @NotNull(message = "Hợp đồng không được để trống")
    private Contract contract;

    @Column(name = "payment_code", unique = true, nullable = false, length = 50)
    @NotBlank(message = "Mã thanh toán không được để trống")
    private String paymentCode;

    @Column(name = "payment_month", nullable = false)
    @NotNull(message = "Tháng thanh toán không được để trống")
    private LocalDate paymentMonth;

    // Chi tiết hóa đơn
    @Column(name = "room_rent", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal roomRent = BigDecimal.ZERO;

    @Column(name = "electricity_amount", precision = 8, scale = 2)
    @Builder.Default
    private BigDecimal electricityAmount = BigDecimal.ZERO;

    @Column(name = "water_amount", precision = 8, scale = 2)
    @Builder.Default
    private BigDecimal waterAmount = BigDecimal.ZERO;

    @Column(name = "electricity_cost", precision = 12, scale = 2)
    private BigDecimal electricityCost;

    @Column(name = "water_cost", precision = 12, scale = 2)
    private BigDecimal waterCost;

    @Column(name = "internet_fee", precision = 10, scale = 2)
    private BigDecimal internetFee;

    @Column(name = "cleaning_fee", precision = 10, scale = 2)
    private BigDecimal cleaningFee;

    @Column(name = "other_fee", precision = 8, scale = 2)
    private BigDecimal otherFee;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Calculated field
    @Transient
    public BigDecimal getTotalAmount() {
        BigDecimal total = BigDecimal.ZERO;

        if (roomRent != null) total = total.add(roomRent);
        if (electricityCost != null) total = total.add(electricityCost);
        if (waterCost != null) total = total.add(waterCost);
        if (internetFee != null) total = total.add(internetFee);
        if (cleaningFee != null) total = total.add(cleaningFee);
        if (otherFee != null) total = total.add(otherFee);

        return total;
    }

    public enum PaymentStatus {
        PENDING, PAID, OVERDUE, TERMINATED
    }
}
