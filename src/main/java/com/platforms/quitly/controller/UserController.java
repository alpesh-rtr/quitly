package com.platforms.quitly.controller;

import com.platforms.quitly.common.ApiResponse;
import com.platforms.quitly.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@AllArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication){
        String email= userService.getProfile(authentication);
        ApiResponse<String> res=new ApiResponse<>(
                true,
                "Profile found!",
                email
        );

        return ResponseEntity.status(HttpStatus.FOUND)
                .body(res);
    }
}
