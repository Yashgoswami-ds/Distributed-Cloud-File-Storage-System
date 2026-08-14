package com.cloudvault.auth.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "Name is Required")
    private String name ;
    @NotBlank(message = "email is Required")
    @Email(message ="Please enter the valid email Address..")
    private  String email;
    @NotBlank(message = "Password is Required")
    private  String password;

}
