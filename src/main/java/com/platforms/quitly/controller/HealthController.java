package com.platforms.quitly.controller;

import com.platforms.quitly.common.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck(){
        ApiResponse<String> res=new ApiResponse<>(
                true,
                "Health alright!",
                "Service is up!"
        );

        return ResponseEntity.status(HttpStatus.OK).body(res);
    }
}
