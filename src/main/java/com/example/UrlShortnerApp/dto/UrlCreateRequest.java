package com.example.UrlShortnerApp.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UrlCreateRequest {
    @NotBlank(message = "longUrl is required")
    private String longUrl;
    private String customUrl;
    private Long expirationInSeconds;
}
