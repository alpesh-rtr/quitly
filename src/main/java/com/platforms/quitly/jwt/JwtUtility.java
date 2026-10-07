package com.platforms.quitly.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtility {

    private final SecretKey secretKey;

    public JwtUtility(@Value("${jwt-secret}") String key) {
        this.secretKey = Keys.hmacShaKeyFor(key.getBytes());
    }

    public String generateToken(String email, UUID id){
       return Jwts
                .builder()
                .subject(id.toString())
                .claim("email",id.toString())
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)))
                .signWith(secretKey)
                .compact();
    }

    public boolean validateJwtToken(String token){
        try{
            Jwts
                    .parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        }
        catch(JwtException | IllegalArgumentException e){
            return false;
        }
    }

    public Claims getClaims(String token){
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String getEmail(String token){
        Claims claims=getClaims(token);
        return claims.get("email",String.class);
    }

    public UUID getId(String token){
        return UUID.fromString(getClaims(token).getSubject());
    }
}
