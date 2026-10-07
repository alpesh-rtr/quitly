package com.platforms.quitly.controller;

import com.platforms.quitly.enums.Provider;
import com.platforms.quitly.model.User;
import com.platforms.quitly.repository.UserRepository;
import com.platforms.quitly.service.AuthService;
import com.platforms.quitly.service.TokenService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class GoogleAuth implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final AuthService authService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User googleUser=(OAuth2User) authentication.getPrincipal();
        User user=userRepository.findByEmail(googleUser.getAttribute("email"))
                .orElseGet(()->{
                    return authService.googleSignIn(googleUser.getAttribute("email"));
                });
        String refreshToken=tokenService.createRefreshToken(user);
        String cookie=tokenService.createCookie(refreshToken).toString();
        response.addHeader(HttpHeaders.SET_COOKIE,cookie);
        response.sendRedirect("http://localhost:8080/");
    }
}