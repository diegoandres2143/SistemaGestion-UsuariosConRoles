package com.joydev.authbackendapi.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.joydev.authbackendapi.entity.dto.AuthRequest;
import com.joydev.authbackendapi.entity.dto.RegisterUserRequest;
import com.joydev.authbackendapi.entity.dto.UpdateUserRequest;
import com.joydev.authbackendapi.entity.dto.UserSummaryResponse;
import com.joydev.authbackendapi.services.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register and login endpoints - no token required")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<Boolean> register(@Valid @RequestBody RegisterUserRequest userToRegister) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(userToRegister));
    }

    @PostMapping("/login")
    @Operation(summary = "Login user")
    public ResponseEntity<UserSummaryResponse> login(@Valid @RequestBody AuthRequest authRequest) {
        UserSummaryResponse user = authService.login(authRequest);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{cedula}")
    @Operation(summary = "Update user data")
    public ResponseEntity<Boolean> updateUser(@PathVariable Long cedula, @Valid @RequestBody UpdateUserRequest userToUpdate) {
        return ResponseEntity.ok(authService.update(cedula, userToUpdate));
    }

    @PostMapping("/{cedula}/disable")
    @Operation(summary = "Disable own account")
    public ResponseEntity<Boolean> disableUser(@PathVariable Long cedula) {
        return ResponseEntity.ok(authService.disable(cedula));
    }
}