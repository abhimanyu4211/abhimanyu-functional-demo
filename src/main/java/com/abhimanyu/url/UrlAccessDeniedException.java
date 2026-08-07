package com.abhimanyu.url;

public class UrlAccessDeniedException extends RuntimeException {
    public UrlAccessDeniedException() {
        super("The current user cannot access this short URL");
    }
}
