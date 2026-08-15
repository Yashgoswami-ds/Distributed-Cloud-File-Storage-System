package com.cloudvault.auth.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.Valid;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private  final SecretKey secretKey;
    private  final long expiration;


    public  JwtService(
            @Value("${jwt.secret}") String secret ,
            @Value("${jwt.expiration}")long expiration)
    {
        this.secretKey= Keys.hmacShaKeyFor(secret.getBytes());
        this.expiration=expiration;

    }

    public String generateToken(String email){
        Date now = new Date();
        Date expiryDate = new Date(now.getTime()+expiration);
        return Jwts
                .builder().
                subject(email).issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey).
                compact();
    }

    public  String extractEmail(String token){
        return  Jwts.parser()
                .verifyWith(secretKey).
                build().parseSignedClaims(token).
                getPayload().
                getSubject();
    }

    public  boolean isTokenValid(String token , String email){
        try{
            String extractEmail= extractEmail(token);
            return  extractEmail.equals(email)&&!isTokenExpired(token);
        }catch (Exception e){
            return  false;
        }
    }

    private  boolean isTokenExpired(String token ){
        Date expirationDate=Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().getExpiration();
        return expirationDate.before(new Date());
    }




}
