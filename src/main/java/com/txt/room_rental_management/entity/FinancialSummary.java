package com.txt.room_rental_management.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "financial_summary",
        uniqueConstraints = @UniqueConstraint(columnNames = {"month_year", "building_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "month_year", nullable = false)
    private LocalDate monthYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "building_id")
    private Building building;

    @Column(name = "total_rooms")
    private Integer totalRooms;

    @Column(name = "occupied_rooms")
    private Integer occupiedRooms;

    @Column(name = "occupancy_rate", precision = 5, scale = 2)
    private BigDecimal occupancyRate;

    @Column(name = "total_revenue", precision = 15, scale = 2)
    private BigDecimal totalRevenue;

    @Column(name = "room_revenue", precision = 15, scale = 2)
    private BigDecimal roomRevenue;

    @Column(name = "utility_revenue", precision = 15, scale = 2)
    private BigDecimal utilityRevenue;

    @Column(name = "other_revenue", precision = 15, scale = 2)
    private BigDecimal otherRevenue;

    @Column(name = "maintenance_costs", precision = 15, scale = 2)
    private BigDecimal maintenanceCosts;

    @Column(name = "other_expenses", precision = 15, scale = 2)
    private BigDecimal otherExpenses;

    @Column(name = "net_income", precision = 15, scale = 2)
    private BigDecimal netIncome;

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}