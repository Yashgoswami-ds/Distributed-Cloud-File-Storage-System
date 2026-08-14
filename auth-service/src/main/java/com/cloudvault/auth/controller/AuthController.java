package com.cloudvault.auth.controller;

import com.cloudvault.auth.dto.RegisterRequest;
import com.cloudvault.auth.dto.UserResponse;
import com.cloudvault.auth.entity.User;
import com.cloudvault.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
