package com.txt.room_rental_management.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
@Data
public class TenantRequest {
    @NotBlank(message = "Ho ten khong duoc de trong")
    private String fullName;

    @NotBlank(message = "So dien thoai khong duoc de trong")
    private String phoneNumber;

    @Email(message = "Email khong hop le")
    private String email;

    private String idCard;
    private LocalDate dateOfBirth;
    private String address;
}
