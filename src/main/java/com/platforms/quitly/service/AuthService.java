package com.platforms.quitly.service;

import com.platforms.quitly.dto.PasswordDTO;
import com.platforms.quitly.dto.UserDTO;
import com.platforms.quitly.enums.Provider;
import com.platforms.quitly.model.User;
import com.platforms.quitly.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final RedisTemplate<String,String> redisTemplate;

    public void signUp(UserDTO userDTO){
        User user=new User();
        user.setEmail(userDTO.getEmail());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        Provider provider=Provider.LOCAL;
        user.setProvider(provider);
        userRepository.save(user);
    }

    public User googleSignIn(String email){
        User newUser=new User();
        Provider provider= Provider.GOOGLE;
        newUser.setProvider(provider);
        newUser.setEmail(email);
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setEmailVerified(true);
        userRepository.save(newUser);
        return newUser;
    }

    public void signIn(UserDTO userDTO){
        if(userRepository.existsByEmail(userDTO.getEmail())){
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userDTO.getEmail(),userDTO.getPassword()));
        }
    }

    public String createVerificationToken(String email){
        String token= UUID.randomUUID().toString();
        User user=userRepository.findByEmail(email).orElseThrow();
        redisTemplate.opsForValue().set(token,user.getId().toString(), Duration.ofMinutes(15));
        return token;
    }

    public UUID verifyEmail(String token){
        UUID userId=UUID.fromString(redisTemplate.opsForValue().get(token));
        if(userId==null){
            return userId;
        }
        else{
            User user=userRepository.findById(userId).orElseThrow();
            user.setEmailVerified(true);
            userRepository.save(user);
        }
        redisTemplate.delete(token);
        return userId;
    }

    public String resetPasswordToken(String email){
        User user=userRepository.findByEmail(email).orElseThrow();
        String userId=user.getId().toString();
        String token=UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(token,userId,Duration.ofMinutes(30));
        return token;
    }

    public void deleteToken(String token){
        redisTemplate.delete(token);
    }

    public void updatePassword(PasswordDTO passwordDTO){
        UUID userId=UUID.fromString(redisTemplate.opsForValue().get(passwordDTO.getToken()));
        User user=userRepository.findById(userId).orElseThrow();
        user.setPassword(passwordEncoder.encode(passwordDTO.getNewPassword()));
        userRepository.save(user);
        deleteToken(passwordDTO.getToken());
    }
}