package com.platforms.quitly.dto;

import jakarta.annotation.Nullable;
import lombok.Data;

@Data
public class UrlDTO {
    private String url;

    @Nullable
    private String alias;
}