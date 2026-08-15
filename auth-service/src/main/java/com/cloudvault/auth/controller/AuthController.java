package com.cloudvault.auth.controller;

import com.cloudvault.auth.dto.AuthResponse;
import com.cloudvault.auth.dto.LoginRequest;
import com.cloudvault.auth.dto.RegisterRequest;
import com.cloudvault.auth.dto.UserResponse;
import com.cloudvault.auth.entity.User;
import com.cloudvault.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private  final AuthService authService;
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
         @Valid @RequestBody RegisterRequest request
    ){
        User user = authService.register(request);


        UserResponse response = UserResponse.builder().id(user.getId())
                        .name(user.getName()).email(user.getEmail()).role(user.getRole())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

@PostMapping("/login")
    public ResponseEntity <AuthResponse>login(@Valid @RequestBody LoginRequest request){
        AuthResponse response =  authService.login(request);

        return  ResponseEntity.ok(response);
    }
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            Authentication authentication
    ) {
        String email = authentication.getName();

        User user = authService.getUserByEmail(email);

        UserResponse response = UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();

        return ResponseEntity.ok(response);
    }
}
