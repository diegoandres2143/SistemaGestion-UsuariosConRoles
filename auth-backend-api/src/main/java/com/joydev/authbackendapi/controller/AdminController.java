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

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminController {

    private final AuthService authService;

    @GetMapping
    public ResponseEntity<List<UserSummaryResponse>> getAllUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserSummaryResponse>> searchUsers(@RequestParam(required = false) String query) {
        return ResponseEntity.ok(authService.searchUsers(query));
    }

    @PostMapping
    public ResponseEntity<Boolean> createUser(@Valid @RequestBody RegisterUserRequest userToRegister) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(userToRegister));
    }

    @PutMapping("/{cedula}")
    public ResponseEntity<Boolean> updateUser(@PathVariable Long cedula, @Valid @RequestBody UpdateUserRequest userToUpdate) {
        return ResponseEntity.ok(authService.update(cedula, userToUpdate));
    }

    @DeleteMapping("/{cedula}")
    public ResponseEntity<Boolean> deleteUser(@PathVariable Long cedula, @RequestParam Long adminCedula) {
        return ResponseEntity.ok(authService.delete(cedula, adminCedula));
    }
}