package com.txt.room_rental_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RoomRequest {
    private Long buildingId;

    @NotBlank(message = "Số phòng không được để trống")
    private String roomNumber;

    private Integer floorNumber;
    private Double price;
    private String description;
    private Integer status;
}
