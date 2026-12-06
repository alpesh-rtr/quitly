
package com.platforms.quitly.service;

import com.platforms.quitly.dto.UrlDTO;
import com.platforms.quitly.model.Url;
import com.platforms.quitly.model.User;
import com.platforms.quitly.repository.UrlRepository;
import com.platforms.quitly.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
            alias = alias.trim();

            if (urlRepository.findByShortCode(alias).isPresent()) {
                throw new IllegalArgumentException("Alias is already taken");
            }

            shortCode = alias;
            url.setAlias(alias);

        } else {
            do {
                shortCode = generateShortCode();
            } while (urlRepository.findByShortCode(shortCode).isPresent());

            url.setAlias(null);
        }

        url.setShortCode(shortCode);

        // Attach user only when authenticated
        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof UUID userId) {

            User user = userRepository.findById(userId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("User not found"));

            url.setUser(user);
        }

        urlRepository.save(url);

        return shortCode;
    }

    public String getOriginalUrl(String code) {
        return urlRepository.findByShortCode(code)
                .orElseThrow(() ->
                        new IllegalArgumentException("Short URL not found"))
                .getLink();
    }

    @Transactional
    public void deleteUrl(String code, UUID userId){
        Url url=urlRepository.findByShortCodeAndUser_Id(code,userId).orElseThrow();
        urlRepository.delete(url);
    }
}

