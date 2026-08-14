package com.cloudvault.auth.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message ="Email is required...")
    @Email(message = "Please enter the valid Email address ")
    private  String email;
    @NotBlank(message ="Password is required...")
    private  String  password ;
}
