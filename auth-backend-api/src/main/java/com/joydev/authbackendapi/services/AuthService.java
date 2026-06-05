package com.joydev.authbackendapi.services;

import org.springframework.stereotype.Service;

import com.joydev.authbackendapi.entity.User;
import com.joydev.authbackendapi.entity.dto.RegisterUserRequest;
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
            .build();
        
        userRepository.save(user);
        return true;
    }
}
