package com.abhimanyu.url;

public class RateLimitExceededException extends RuntimeException {
    public RateLimitExceededException(int requestLimit, long windowMillis) {
        super(
                "Rate limit exceeded: "
                        + requestLimit
                        + " requests per "
                        + (windowMillis / 1000)
                        + " seconds"
        );
    }
}
