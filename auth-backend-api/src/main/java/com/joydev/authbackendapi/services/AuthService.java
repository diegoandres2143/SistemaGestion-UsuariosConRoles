package com.joydev.authbackendapi.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.joydev.authbackendapi.entity.User;
import com.joydev.authbackendapi.entity.UserType;
import com.joydev.authbackendapi.entity.dto.AuthRequest;
import com.joydev.authbackendapi.entity.dto.RegisterUserRequest;
import com.joydev.authbackendapi.entity.dto.UpdateUserRequest;
import com.joydev.authbackendapi.entity.dto.UserSummaryResponse;
import com.joydev.authbackendapi.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    
    public boolean register(RegisterUserRequest userToRegister) {
        if (userRepository.existsByUsername(userToRegister.getUsername()))
            throw new IllegalArgumentException("Username already exist: "+ userToRegister.getUsername());

        if (userRepository.existsByEmail(userToRegister.getEmail()))
            throw new IllegalArgumentException("Email already exist: "+ userToRegister.getEmail());

        if (userRepository.existsByCedula(userToRegister.getCedula()))
            throw new IllegalArgumentException("Cedula already exist: "+ userToRegister.getCedula());

        User user = User.builder()
            .username(userToRegister.getUsername())
            .password(userToRegister.getPassword())
            .email(userToRegister.getEmail())
            .cedula(userToRegister.getCedula())
            .userType(userToRegister.getUserType() == null ? UserType.CLIENT : userToRegister.getUserType())
            .build();
        
        userRepository.save(user);
        return true;
    }

    public UserSummaryResponse login(AuthRequest authRequest) {
        String email = authRequest.getEmail();
        if (!userRepository.existsByEmail(email))
            throw new IllegalArgumentException("Incorrect Email or Password");

        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("Incorrect Email or Password"));

        if (!user.getPassword().equals(authRequest.getPassword()))
            throw new IllegalArgumentException("Incorrect Email or Password");

        return toSummary(user);
    }

    public boolean update(Long cedula, UpdateUserRequest userToUpdate) {
        User user = userRepository.findByCedula(cedula)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + cedula));

        // Validar que username y email no estén en uso por otro usuario
        if (!user.getUsername().equals(userToUpdate.getUsername()) && userRepository.existsByUsername(userToUpdate.getUsername()))
            throw new IllegalArgumentException("Username already exist: " + userToUpdate.getUsername());

        if (!user.getEmail().equals(userToUpdate.getEmail()) && userRepository.existsByEmail(userToUpdate.getEmail()))
            throw new IllegalArgumentException("Email already exist: " + userToUpdate.getEmail());

        user.setUsername(userToUpdate.getUsername());
        user.setEmail(userToUpdate.getEmail());
        String newPassword = userToUpdate.getPassword();
        if (newPassword != null && !newPassword.isBlank()) {
            user.setPassword(newPassword);
        }

        if (userToUpdate.getUserType() != null) {
            user.setUserType(userToUpdate.getUserType());
        }
        
        // Actualizar enabled solo si viene explícitamente (no null)
        if (userToUpdate.getEnabled() != null) {
            user.setEnabled(userToUpdate.getEnabled());
        }

        userRepository.save(user);
        return true;
    }

    public boolean disable(Long cedula) {
        if (!userRepository.existsByCedula(cedula))
            throw new IllegalArgumentException("User not found: " + cedula);

        User user = userRepository.findByCedula(cedula)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + cedula));

        user.setEnabled(false);
        userRepository.save(user);
        return true;
    }

    public boolean delete(Long targetCedula, Long adminCedula) {
        if (targetCedula.equals(adminCedula))
            throw new IllegalArgumentException("Admin can not delete itself");

        if (!userRepository.existsByCedula(targetCedula))
            throw new IllegalArgumentException("User not found: " + targetCedula);

        userRepository.deleteById(targetCedula);
        return true;
    }

    public List<UserSummaryResponse> getAllUsers() {
        return userRepository.findAll().stream()
            .map(this::toSummary)
            .toList();
    }

    public List<UserSummaryResponse> searchUsers(String query) {
        if (query == null || query.isBlank()) {
            return getAllUsers();
        }

        String normalizedQuery = query.toLowerCase();

        return userRepository.findAll().stream()
            .filter(user -> user.getUsername().toLowerCase().contains(normalizedQuery)
                || user.getEmail().toLowerCase().contains(normalizedQuery))
            .map(this::toSummary)
            .toList();
    }

    private UserSummaryResponse toSummary(User user) {
        return UserSummaryResponse.builder()
            .cedula(user.getCedula())
            .username(user.getUsername())
            .email(user.getEmail())
            .userType(user.getUserType())
            .enabled(user.isEnabled())
            .build();
    }
}
