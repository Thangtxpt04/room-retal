package com.txt.room_rental_management.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "Username khong duoc de trong")
    @Size(min = 3, max = 50, message = "Username phai tu 3-50 ky tu" )
    private String username;

    @NotBlank(message = "Password khong duoc de trong")
    @Size(min = 6, message = "Password toi thieu 6 ky tu")
    private String password;

    @NotBlank(message = "Ho ten khong duoc de trong")
    private String fullName;

    @Email(message = "Email khong hop le")
    private String email;

    private String phone;
}