package com.platforms.quitly.controller;

import com.platforms.quitly.common.ApiResponse;
import com.platforms.quitly.common.AuthResponse;
import com.platforms.quitly.jwt.JwtUtility;
import com.platforms.quitly.model.RefreshToken;
import com.platforms.quitly.model.User;
import com.platforms.quitly.repository.TokenRepository;
import com.platforms.quitly.service.TokenService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/auth/v1")
@AllArgsConstructor
public class Refresh {

    private final TokenRepository tokenRepository;
    private final TokenService tokenService;
    private final JwtUtility jwtUtility;

    @GetMapping("/refresh")
    public ResponseEntity<?> getRefreshToken(@CookieValue("refreshToken") String refreshToken){
        RefreshToken token=tokenRepository.findByRefreshToken(UUID.fromString(refreshToken));
        if(token.getExpiresAt().isBefore(LocalDateTime.now())){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse(
                            null,
                            null,
                            null
                    ));
        }
        User user=token.getUser();
        String newRefreshToken=tokenService.createRefreshToken(user);
        ResponseCookie cookie=tokenService.createCookie(newRefreshToken);
        String accessToken=jwtUtility.generateToken(token.getUser().getEmail(),token.getUser().getId());
        AuthResponse authResponse=new AuthResponse(
                accessToken,
                user.getEmail(),
                token.getUser().getId().toString()
        );
        return ResponseEntity.status(HttpStatus.OK)
                .header(HttpHeaders.SET_COOKIE,cookie.toString())
                .body(new ApiResponse<>(
                        true,
                        "Token granted",
                        authResponse
                ));
    }
}