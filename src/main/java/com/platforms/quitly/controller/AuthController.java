package com.platforms.quitly.controller;

import com.platforms.quitly.common.ApiResponse;
import com.platforms.quitly.common.AuthResponse;
import com.platforms.quitly.dto.PasswordDTO;
import com.platforms.quitly.dto.UserDTO;
import com.platforms.quitly.jwt.JwtUtility;
import com.platforms.quitly.model.RefreshToken;
import com.platforms.quitly.model.User;
import com.platforms.quitly.repository.TokenRepository;
import com.platforms.quitly.repository.UserRepository;
import com.platforms.quitly.service.AuthService;
import com.platforms.quitly.service.EmailService;
import com.platforms.quitly.service.TokenService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/auth/v1")
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final EmailService emailService;
    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final JwtUtility jwtUtility;
    private final RedisTemplate<String,String> redisTemplate;
    private final TokenRepository tokenRepository;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/sign-up")
    public ResponseEntity<?> signUp(@RequestBody UserDTO userDTO){
        authService.signUp(userDTO);
        emailService.sendVerificationMail(userDTO.getEmail());
        ApiResponse<Void> response=new ApiResponse<>(
                true,
                "Account created successfully!",
                null
        );
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/sign-in")
    public ResponseEntity<?> signIn(@RequestBody UserDTO userDTO){


        Authentication authentication=authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                userDTO.getEmail(),
                userDTO.getPassword()
        ));

            User user=userRepository.findByEmail(userDTO.getEmail()).orElseThrow();
            String refreshToken= tokenService.createRefreshToken(user);
            String cookie=tokenService.createCookie(refreshToken).toString();
            String jwtToken=jwtUtility.generateToken(user.getEmail(),user.getId());
            AuthResponse response=new AuthResponse(
                    jwtToken,
                    null,
                    null
            );
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .header(HttpHeaders.SET_COOKIE,cookie)
                    .body(response);
    }

    @GetMapping("/email/verify")
    public ResponseEntity<Void> verifyEmail(
            @RequestParam String token) {

        UUID id = authService.verifyEmail(token);

        User user = userRepository.findById(id)
                .orElseThrow();

        String refreshToken =
                tokenService.createRefreshToken(user);

        String cookie =
                tokenService.createCookie(refreshToken).toString();

        return ResponseEntity
                .status(HttpStatus.FOUND)
                .header(HttpHeaders.SET_COOKIE, cookie)
                .location(URI.create(
                        "https://www.quitly.site/app/dashboard"
                ))
                .build();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> sendForgotPasswordEmail(@RequestBody UserDTO userDTO){
        emailService.sendResetPasswordEmail(userDTO.getEmail());
        ApiResponse<Void> res=new ApiResponse<>(
                true,
                "Reset mail sent",
                null
        );
        return ResponseEntity.status(HttpStatus.OK)
                .body(res);
    }

    @GetMapping("/reset-password")
    public ResponseEntity<Void> forgotPassword(
            @RequestParam String token) {

        URI redirectUri = UriComponentsBuilder
                .fromUriString(
                        "https://quitly.site/reset-password"
                )
                .queryParam("token", token)
                .build()
                .encode()
                .toUri();

        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(redirectUri)
                .build();
    }

    @PostMapping("/update-password")
    public ResponseEntity<?> resetPassword(@RequestBody PasswordDTO passwordDTO){
        authService.updatePassword(passwordDTO);
        ApiResponse<Void> res=new ApiResponse<>(
                true,
                "Password changed Successfully",
                null
        );
        return ResponseEntity.status(HttpStatus.OK)
                .body(res);
    }

    @PostMapping("/sign-out")
    public ResponseEntity<?> signOut(@CookieValue(value = "refreshToken",required = false) String refreshToken){

        RefreshToken token=tokenRepository.findByRefreshToken(UUID.fromString(refreshToken));
        tokenRepository.delete(token);
        String loggedOutToken="";
        String cookie=tokenService.createCookie(loggedOutToken).toString();
        ApiResponse<Void> res=new ApiResponse<>(
                true,
                "Logged out!",
                null
        );
        return ResponseEntity.status(HttpStatus.OK)
                .header(HttpHeaders.SET_COOKIE,cookie)
                .body(res);
    }

    @GetMapping("/resend-email")
    public ResponseEntity<?> resendEmail(String email){
        emailService.sendVerificationMail(email);
        ApiResponse<String> res=new ApiResponse<>(
                true,
                "Email sent",
                null
        );

        return ResponseEntity.status(HttpStatus.OK).body(res);
    }
}