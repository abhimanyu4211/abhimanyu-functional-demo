package com.abhimanyu.url;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateUrlRateLimiterTest {
    @Test
    void limitsCreateRequestsPerUser() {
        CreateUrlRateLimiter limiter = new CreateUrlRateLimiter(2, 60);

        assertDoesNotThrow(() -> limiter.checkLimit("user-1"));
        assertDoesNotThrow(() -> limiter.checkLimit("user-1"));
        assertThrows(
                RateLimitExceededException.class,
                () -> limiter.checkLimit("user-1")
        );
    }

    @Test
    void tracksUsersIndependently() {
        CreateUrlRateLimiter limiter = new CreateUrlRateLimiter(1, 60);

        assertDoesNotThrow(() -> limiter.checkLimit("user-1"));
        assertDoesNotThrow(() -> limiter.checkLimit("user-2"));
    }
}
