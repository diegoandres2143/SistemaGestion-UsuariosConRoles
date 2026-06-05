package com.joydev.authbackendapi.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@Tag(name = "Admin users", description = "Admin endpoints for user management")
public class AdminController {

    private final AuthService authService;

    @GetMapping
    @Operation(summary = "List all users", description = "Returns name, email, role and enabled state for all users.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Users found", content = @Content(schema = @Schema(implementation = UserSummaryResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server Error")
        }
    )
    public ResponseEntity<List<UserSummaryResponse>> getAllUsers() {
        try {
            return ResponseEntity.ok(authService.getAllUsers());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(List.of());
        }
    }

    @GetMapping("/search")
    @Operation(summary = "Search users", description = "Search users by username or email.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Users found", content = @Content(schema = @Schema(implementation = UserSummaryResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server Error")
        }
    )
    public ResponseEntity<List<UserSummaryResponse>> searchUsers(@RequestParam(required = false) String query) {
        try {
            return ResponseEntity.ok(authService.searchUsers(query));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(List.of());
        }
    }

    @PostMapping
    @Operation(summary = "Create user with role", description = "Creates a new user and allows assigning a role.",
        responses = {
            @ApiResponse(responseCode = "201", description = "User created", content = @Content(schema = @Schema(implementation = Boolean.class))),
            @ApiResponse(responseCode = "500", description = "Internal server Error")
        }
    )
    public ResponseEntity<Boolean> createUser(@Valid @RequestBody RegisterUserRequest userToRegister) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(userToRegister));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    @PutMapping("/{cedula}")
    @Operation(summary = "Update any user", description = "Updates user data and role for any user.",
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

    @DeleteMapping("/{cedula}")
    @Operation(summary = "Delete any user", description = "Permanently deletes a user from the database. Admin cannot delete itself.",
        responses = {
            @ApiResponse(responseCode = "200", description = "User deleted", content = @Content(schema = @Schema(implementation = Boolean.class))),
            @ApiResponse(responseCode = "500", description = "Internal server Error")
        }
    )
    public ResponseEntity<Boolean> deleteUser(@PathVariable Long cedula, @RequestParam Long adminCedula) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(authService.delete(cedula, adminCedula));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }
}