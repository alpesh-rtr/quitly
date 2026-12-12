
package com.platforms.quitly.service;

import com.platforms.quitly.dto.UrlDTO;
import com.platforms.quitly.model.Url;
import com.platforms.quitly.model.User;
import com.platforms.quitly.repository.UrlRepository;
import com.platforms.quitly.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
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
        url.setUrl(urlDTO.getUrl());

        // Attach user only when authenticated
        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof UUID userId) {

            User user = userRepository.findById(userId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("User not found"));

            url.setUser(user);
        }

        // Custom alias: do not regenerate
        if (urlDTO.getAlias() != null) {

            url.setShortCode(urlDTO.getAlias());
            urlRepository.saveAndFlush(url);

            return urlDTO.getAlias();
        }

        // Generate unique random code
        int maxRetries = 5;

        for (int i = 0; i < maxRetries; i++) {

            String code = generateShortCode();
            url.setShortCode(code);

            try {
                urlRepository.saveAndFlush(url);
                return code;

            } catch (DataIntegrityViolationException ex) {

                if (i == maxRetries - 1) {
                    throw new RuntimeException(
                            "Unable to generate a unique short code. Please try again.",
                            ex
                    );
                }
            }
        }

        throw new RuntimeException("Short code generation failed.");
    }


    public String getOriginalUrl(String code) {
        return urlRepository.findByShortCode(code)
                .orElseThrow(() ->
                        new IllegalArgumentException("Url not found"))
                .getUrl();
    }

    @Transactional
    public void deleteUrl(String code, UUID userId){
        Url url=urlRepository.findByShortCodeAndUser_Id(code,userId).orElseThrow();
        urlRepository.delete(url);
    }
}