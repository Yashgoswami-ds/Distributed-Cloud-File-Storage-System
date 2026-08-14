package com.cloudvault.auth.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id ;
    @Column(nullable = false)

     private String name ;
    @Column(nullable = false)

    private  String email;
    @Column(nullable = false, length = 255)
    private  String password;

    @Column(nullable = false)
    private  String role;
}
