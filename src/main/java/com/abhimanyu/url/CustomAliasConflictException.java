package com.abhimanyu.url;

public class CustomAliasConflictException extends RuntimeException {
    public CustomAliasConflictException(String customAlias) {
        super("Custom alias is already in use or reserved: " + customAlias);
    }
}
