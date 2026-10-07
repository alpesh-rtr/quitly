package com.platforms.quitly.service;

import com.platforms.quitly.dto.UrlDTO;
import com.platforms.quitly.model.Url;
import com.platforms.quitly.model.User;
import com.platforms.quitly.repository.UrlRepository;
import com.platforms.quitly.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
public class UrlService {

    private final UserRepository userRepository;
    private final UrlRepository urlRepository;

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALPHABET =
            "23456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz";

    public String generateShortCode() {
        int length = 7;
        StringBuilder code = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            code.append(ALPHABET.charAt(
                    RANDOM.nextInt(ALPHABET.length())
            ));
        }

        return code.toString();
    }

    public String saveUrl(UrlDTO urlDTO, Authentication authentication) {

        Url url = new Url();
        url.setCreatedAt(LocalDateTime.now());
        url.setLink(urlDTO.getUrl());

        String alias = urlDTO.getAlias();
        String shortCode;

        if (alias != null && !alias.isBlank()) {
            shortCode = alias;
            url.setAlias(alias);
        } else {
            shortCode = generateShortCode();
            url.setAlias(null);
        }

        url.setShortCode(shortCode);

        // Attach user only when logged in
        if (authentication != null) {
            UUID userId = (UUID) authentication.getPrincipal();

            User user = userRepository.findById(userId)
                    .orElseThrow();

            url.setUser(user);
        }

        urlRepository.save(url);

        return shortCode;
    }

    public String getOriginalUrl(String code){
        return urlRepository.findByShortCode(code).orElseThrow().getLink();
    }

    
}