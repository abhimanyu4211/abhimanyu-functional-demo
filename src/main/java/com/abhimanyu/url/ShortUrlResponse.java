package com.abhimanyu.url;

import java.time.Instant;

public record ShortUrlResponse(
        String shortKey,
        String shortUrl,
        String longUrl,
        String userId,
        Instant expirationTime
) {
}
