package com.txt.room_rental_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomResponse {
    private Long id;
    private Long buildingId;
    private String buildingName;
    private String roomNumber;
    private Integer floorNumber;
    private BigDecimal price;
    private String description;
    private List<String> images;
    private String status;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private ContractResponse activeContract;
}
