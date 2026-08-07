package com.abhimanyu.url;

public class UrlNotFoundException extends RuntimeException {
    public UrlNotFoundException(String shortKey) {
        super("No URL exists for short key: " + shortKey);
    }
}
