package com.abhimanyu.url;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateShortUrlRequest(
        @NotBlank(message = "URL must not be blank")
        @Size(max = 4096, message = "URL must not exceed 4096 characters")
        String url,

        @NotNull(message = "Expiration time is required")
        @Future(message = "Expiration time must be in the future")
        Instant expirationTime,

        @Pattern(
                regexp = "^[A-Za-z0-9_-]{4,43}$",
                message = "Custom alias must be 4-43 URL-safe characters"
        )
        String customAlias
) {
}
