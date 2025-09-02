package com.txt.room_rental_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BuildingRequest {
    @NotBlank(message = "Ten toa nha khong duoc de trong")
    private String name;

    @NotBlank(message = "Dia chi khong duoc de trong")
    private String address;

    private String description;
    private String status;
}

