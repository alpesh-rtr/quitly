package com.platforms.quitly.controller;

import com.platforms.quitly.common.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/diagnostics")
public class HealthController {

    private static final Logger log =
            LoggerFactory.getLogger(HealthController.class);

    @GetMapping("/health-check")
    public ResponseEntity<?> healthCheck(){
        log.info("UptimeRobot called Quitly health endpoint");
        ApiResponse<String> res=new ApiResponse<>(
                true,
                "Health alright!",
                "Service is up!"
        );

        return ResponseEntity.status(HttpStatus.OK).body(res);
    }
}