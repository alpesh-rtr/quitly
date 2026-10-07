package com.platforms.quitly.service;

import com.platforms.quitly.model.RefreshToken;
import com.platforms.quitly.model.User;
import com.platforms.quitly.repository.TokenRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
public class TokenService {
    private final TokenRepository tokenRepository;

    public String createRefreshToken(User user){
        RefreshToken refreshToken=new RefreshToken();
        UUID token=UUID.randomUUID();
        refreshToken.setRefreshToken(token);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(7));
        refreshToken.setUser(user);
        tokenRepository.save(refreshToken);
        return token.toString();
    }

    public ResponseCookie createCookie(String token){
        return ResponseCookie.from("refreshToken",token)
                .httpOnly(true)
                .path("/auth/v1")
                .secure(true)
                .maxAge(Duration.ofDays(7))
                .sameSite("Strict")
                .build();
    }
}