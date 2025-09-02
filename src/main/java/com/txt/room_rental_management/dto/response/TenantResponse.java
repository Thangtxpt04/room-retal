package com.txt.room_rental_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantResponse {
    private Long id;
    private String fullName;
    private String phoneNumber;
    private String email;
    private String idCard;
    private LocalDate dateOfBirth;
    private String address;
    private String avatar;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ContractResponse> activeContracts;
}
