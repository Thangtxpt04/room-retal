package com.txt.room_rental_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ContractRequest {
    private Long roomId;
    private Long tenantId;

    @NotBlank(message = "Mã hợp đồng không được để trống")
    private String contractCode;

    private LocalDate startDate;
    private LocalDate endDate;
    private Double electricityPrice;
    private Double waterPrice;
    private Double internetFee;
    private Double cleaningFee;
    private Double depositAmount;
    private String notes;
}
