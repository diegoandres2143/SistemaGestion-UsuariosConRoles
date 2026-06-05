package com.joydev.authbackendapi.entity.dto;

import com.joydev.authbackendapi.entity.UserType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RegisterUserRequest {
    @NotNull(message = "Cedula is required")
    private Long cedula;

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password; 

    private UserType userType = UserType.CLIENT;
}
