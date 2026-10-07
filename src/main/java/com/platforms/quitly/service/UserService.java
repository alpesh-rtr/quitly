package com.platforms.quitly.service;

import com.platforms.quitly.model.User;
import com.platforms.quitly.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;


    public String getProfile(Authentication authentication){
        UUID userId=(UUID) authentication.getPrincipal();
        User user=userRepository.findById(userId).orElseThrow();
        return user.getEmail();
    }
}
