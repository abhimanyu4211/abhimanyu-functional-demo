package com.abhimanyu.url;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class CreateUrlRateLimiter {
    private final int requestLimit;
    private final long windowMillis;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public CreateUrlRateLimiter(
            @Value("${url-shortener.rate-limit.requests:10}") int requestLimit,
            @Value("${url-shortener.rate-limit.window-seconds:60}") long windowSeconds
    ) {
        if (requestLimit < 1 || windowSeconds < 1) {
            throw new IllegalArgumentException("Rate-limit settings must be positive");
        }
        this.requestLimit = requestLimit;
        this.windowMillis = Duration.ofSeconds(windowSeconds).toMillis();
    }

    public void checkLimit(String userId) {
        long now = System.currentTimeMillis();
        AtomicBoolean accepted = new AtomicBoolean(false);

        windows.compute(userId, (ignored, current) -> {
            if (current == null || now - current.startedAt() >= windowMillis) {
                accepted.set(true);
                return new Window(now, 1);
            }
            if (current.requestCount() < requestLimit) {
                accepted.set(true);
                return new Window(current.startedAt(), current.requestCount() + 1);
            }
            return current;
        });

        if (!accepted.get()) {
            throw new RateLimitExceededException(requestLimit, windowMillis);
        }
    }

    private record Window(long startedAt, int requestCount) {
    }
}
