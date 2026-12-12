package com.platforms.quitly.exceptions;

import com.platforms.quitly.common.ApiResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<?> badCredentials(BadCredentialsException exception){
        ApiResponse<Void> res=new ApiResponse<>(
                false,
                "Incorrect username or password",
                null
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(res);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> urlNotFound(IllegalArgumentException exception){
        ApiResponse<Void> res=new ApiResponse<>(
                false,
                "Url not available in records!",
                null
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(res);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> duplicateRecordFound(DataIntegrityViolationException exception){
        ApiResponse<Void> res=new ApiResponse<>(
                false,
                "Use a different name",
                null
        );
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(res);
    }
}

