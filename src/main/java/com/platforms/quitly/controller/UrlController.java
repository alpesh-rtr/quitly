
package com.platforms.quitly.controller;

import com.platforms.quitly.common.ApiResponse;
import com.platforms.quitly.dto.UrlDTO;
import com.platforms.quitly.model.Url;
import com.platforms.quitly.repository.UrlRepository;
import com.platforms.quitly.service.UrlService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
public class UrlController {

    private final UrlService urlService;
    private final UrlRepository urlRepository;

    @PostMapping("/url/shorten")
    public ResponseEntity<?> getShortUrl(
            @RequestBody UrlDTO urlDTO,
            Authentication authentication) {

        // Custom aliases require authentication.
        if (urlDTO.getAlias() != null
                && !urlDTO.getAlias().isBlank()
                && (authentication == null
                || !authentication.isAuthenticated())) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>(
                            false,
                            "Login required for custom aliases",
                            null
                    ));
        }

        String shortUrl = "https://quitly.site/"
                + urlService.saveUrl(urlDTO, authentication);

        ApiResponse<String> res = new ApiResponse<>(
                true,
                "Url Generated",
                shortUrl
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @Transactional
    @GetMapping("/{code}")
    public ResponseEntity<?> redirectUrl(
            @PathVariable String code) {

        Url url=urlRepository.findByShortCode(code).orElseThrow();
        String originalUrl = urlService.getOriginalUrl(code);
        urlRepository.incrementClicks(code);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }

    @GetMapping("/get-all-links")
    public ResponseEntity<?> getAllLinks(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        UUID userId = (UUID) authentication.getPrincipal();

        List<Url> urls = urlRepository
                .findAllByUser_IdOrderByCreatedAtDesc(userId);

        ApiResponse<List<Url>> res = new ApiResponse<>(
                true,
                "Records found",
                urls
        );

        return ResponseEntity.ok(res);
    }

    @DeleteMapping("/delete-url/{code}")
    public ResponseEntity<?> deleteUrl(@PathVariable String code, Authentication authentication){
        UUID userId=(UUID) authentication.getPrincipal();
        urlService.deleteUrl(code,userId);
        return ResponseEntity.noContent().build();
    }
}
