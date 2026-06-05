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
    @Operation(summary = "Register a new user", description = "Action to register a new user into the aplication.", 
        responses = {
            @ApiResponse(responseCode = "201", description = "User created", content = @Content(schema = @Schema(implementation = Boolean.class))),
            @ApiResponse(responseCode = "500", description = "Internal server Error")
        }
    )
    public ResponseEntity<Boolean> postMethodName(@Valid @RequestBody RegisterUserRequest userToRegister) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(userToRegister));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    @PostMapping("/login")
    @Operation(summary = "Login user with password", description = "Action to login a user into the aplication.", 
        responses = {
            @ApiResponse(responseCode = "201", description = "User authenticated", content = @Content(schema = @Schema(implementation = Boolean.class))),
            @ApiResponse(responseCode = "500", description = "Internal server Error")
        }
    )
    public ResponseEntity<Boolean> postMethodLogin(@Valid @RequestBody AuthRequest authRequest) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(authService.login(authRequest));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    @PutMapping("/{cedula}")
    @Operation(summary = "Update user data", description = "Action to update an existing user in the aplication.",
        responses = {
            @ApiResponse(responseCode = "200", description = "User updated", content = @Content(schema = @Schema(implementation = Boolean.class))),
            @ApiResponse(responseCode = "500", description = "Internal server Error")
        }
    )
    public ResponseEntity<Boolean> updateUser(@PathVariable Long cedula, @Valid @RequestBody UpdateUserRequest userToUpdate) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(authService.update(cedula, userToUpdate));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    @PostMapping("/{cedula}/disable")
    @Operation(summary = "Disable own account", description = "Action to disable the current user account.",
        responses = {
            @ApiResponse(responseCode = "200", description = "User disabled", content = @Content(schema = @Schema(implementation = Boolean.class))),
            @ApiResponse(responseCode = "500", description = "Internal server Error")
        }
    )
    public ResponseEntity<Boolean> disableUser(@PathVariable Long cedula) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(authService.disable(cedula));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }
}