package com.platforms.quitly.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserDTO {

    @NotBlank(message = "Email is required!")
    private String email;

    private String password;
}