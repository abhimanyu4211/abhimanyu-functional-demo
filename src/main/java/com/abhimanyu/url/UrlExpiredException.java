package com.abhimanyu.url;

public class UrlExpiredException extends RuntimeException {
    public UrlExpiredException(String shortKey) {
        super("The URL has expired for short key: " + shortKey);
    }
}
