package com.cloudvault.auth.service;

import com.cloudvault.auth.dto.AuthResponse;
import com.cloudvault.auth.dto.LoginRequest;
import com.cloudvault.auth.dto.RegisterRequest;
import com.cloudvault.auth.dto.UserResponse;
import com.cloudvault.auth.entity.User;
import com.cloudvault.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class AuthService {

    private  final UserRepository userRepository;
    private   final PasswordEncoder passwordEncoder;
    private  final JwtService jwtService;
    public User register (RegisterRequest request){
        if(userRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Email already Registered");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("USER")
                .build();
        return userRepository.save(user);
    }

    public AuthResponse login (LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException(" Invalid Email or password "));
        if(!passwordEncoder.matches(request.getPassword(),user.getPassword())){
                    throw new RuntimeException("invalid Email or Password..");
        }

        String token =  jwtService.generateToken(user.getEmail());
        return AuthResponse.builder().
                token(token)
                .user(UserResponse
                        .builder()
                        .id(user.getId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .build()
                ).build();
    }
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

}
