package com.platforms.quitly.controller;

import com.platforms.quitly.common.ApiResponse;
import com.platforms.quitly.dto.UrlDTO;
import com.platforms.quitly.model.Url;
import com.platforms.quitly.model.User;
import com.platforms.quitly.repository.UrlRepository;
import com.platforms.quitly.repository.UserRepository;
import com.platforms.quitly.service.UrlService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@AllArgsConstructor
public class UrlController {

    private final UrlService urlService;
    private final UserRepository userRepository;
    private final UrlRepository urlRepository;

    @PostMapping("/url/shorten")
    public ResponseEntity<?> getShortUrl(
            @RequestBody UrlDTO urlDTO,
            Authentication authentication) {

        if (urlDTO.getAlias() != null &&
                !urlDTO.getAlias().isBlank() &&
                authentication == null) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>(
                            false,
                            "Login required for custom aliases",
                            null
                    ));
        }

        String shortUrl = "http://localhost:8080/"
                + urlService.saveUrl(urlDTO, authentication);

        ApiResponse<String> res = new ApiResponse<>(
                true,
                "Url Generated",
                shortUrl
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @GetMapping("/{code}")
    public ResponseEntity<?> redirectUrl(@PathVariable String code){
        String originalUrl= urlService.getOriginalUrl(code);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }

    @GetMapping("/get-all-links")
    public ResponseEntity<?> getAllLinks(String email){
        User user=userRepository.findByEmail(email).orElseThrow();
        List<Url> urls=urlRepository.findAllByUser_IdOrderByCreatedAtDesc(user.getId());
        ApiResponse<List<Url>> res=new ApiResponse<>(
                true,
                "Records found",
                urls
        );

        return ResponseEntity.status(HttpStatus.FOUND).body(res);
    }


}