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
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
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
    public ResponseEntity<?> verifyEmail(@RequestParam String token, HttpServletResponse redirection) throws IOException {
        UUID id=authService.verifyEmail(token);
        User user=userRepository.findById(id).orElseThrow();
        String refreshToken= tokenService.createRefreshToken(user);
        String cookie=tokenService.createCookie(refreshToken).toString();
        ApiResponse<Void> response=new ApiResponse<>(
                true,
                "Email verified",
                null
        );
        redirection.addHeader(HttpHeaders.SET_COOKIE,cookie);
        redirection.sendRedirect("http://localhost:5173/");
        return ResponseEntity.status(HttpStatus.OK).body(response);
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

    @PostMapping("/reset-password")
    public ResponseEntity<?> forgotPassword(HttpServletResponse response,@PathVariable String token) throws IOException{
        ApiResponse<Void> res=new ApiResponse<>(
                true,
                "Reset Initiated",
                null
        );
        response.sendRedirect("http://localhost:8080/reset-password?token="+token);
        return ResponseEntity.status(HttpStatus.OK)
                .body(res);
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
}