package com.abhimanyu.url;

public class MissingUserIdException extends RuntimeException {
    public MissingUserIdException() {
        super("X-User-Id header is required");
    }
}
