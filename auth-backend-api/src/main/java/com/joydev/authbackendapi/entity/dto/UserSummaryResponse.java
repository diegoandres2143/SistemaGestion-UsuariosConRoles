package com.joydev.authbackendapi.entity.dto;

import com.joydev.authbackendapi.entity.UserType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserSummaryResponse {
    private Long cedula;
    private String username;
    private String email;
    private UserType userType;
    private boolean enabled;
}