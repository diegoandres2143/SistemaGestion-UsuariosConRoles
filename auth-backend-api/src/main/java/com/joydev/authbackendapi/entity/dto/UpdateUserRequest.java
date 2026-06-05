package com.joydev.authbackendapi.entity.dto;

import com.joydev.authbackendapi.entity.UserType;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateUserRequest {
    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    private UserType userType;

    private Boolean enabled; 
}