package com.example.proyecto.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@Service 
public class JWTService {
    
    private SecretKey CLAVE_SECRETA = Jwts.SIG.HS256.key().build();

    private static final long EXPIRATION_TIME = 86400000;

    public String generateToken(String email, String role){
        return Jwts
        .builder()
        .claim("email", email)
        .issuedAt(new Date(System.currentTimeMillis()))
        .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
        .signWith(CLAVE_SECRETA)
        .compact();
    }

    public String extractEmail(String token){
        return extractAllClaims(token).get("email", String.class);
    }

    // Obtener los datos del token
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(CLAVE_SECRETA)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Comprobar si el token es válido
    public boolean isTokenValid(String token, String email) {
        String tokenEmail = extractEmail(token);

        return tokenEmail.equals(email) && !isTokenExpired(token);
    }

    // Comprobar si el token ha caducado
    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }
}
