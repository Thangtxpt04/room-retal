package com.txt.room_rental_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private Integer totalBuildings;
    private Integer totalRooms;
    private Integer occupiedRooms;
    private Integer availableRooms;
    private BigDecimal occupancyRate;
    private Integer totalTenants;
    private Integer activeContracts;
    private Integer pendingPayments;
    private BigDecimal monthlyRevenue;
    private BigDecimal yearlyRevenue;
    private List<PaymentResponse> recentPayments;
    private List<ContractResponse> expiringContracts;
    private List<NotificationResponse> urgentNotifications;
}
