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
public class FinancialSummaryResponse {
    private Long id;
    private LocalDate monthYear;
    private Long buildingId;
    private String buildingName;
    private Integer totalRooms;
    private Integer occupiedRooms;
    private BigDecimal occupancyRate;
    private BigDecimal totalRevenue;
    private BigDecimal roomRevenue;
    private BigDecimal utilityRevenue;
    private BigDecimal otherRevenue;
    private BigDecimal maintenanceCosts;
    private BigDecimal otherExpenses;
    private BigDecimal netIncome;
    private LocalDateTime createdAt;
}
