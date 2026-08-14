package com.cloudvault.auth.service;

import com.cloudvault.auth.dto.RegisterRequest;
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

}
