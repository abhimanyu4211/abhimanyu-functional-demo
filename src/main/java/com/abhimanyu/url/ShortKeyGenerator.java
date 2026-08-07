package com.abhimanyu.url;

import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Component
public class ShortKeyGenerator {
    static final int INITIAL_KEY_LENGTH = 8;
    private static final String BASE62_ALPHABET =
            "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final BigInteger BASE = BigInteger.valueOf(BASE62_ALPHABET.length());

    public String generate(String value, int collisionAttempt) {
        String encoded = encodeBase62(sha256(value));
        int length = Math.min(INITIAL_KEY_LENGTH + collisionAttempt, encoded.length());
        return encoded.substring(0, length);
    }

    private String encodeBase62(byte[] bytes) {
        BigInteger value = new BigInteger(1, bytes);
        StringBuilder encoded = new StringBuilder();

        while (value.signum() > 0) {
            BigInteger[] quotientAndRemainder = value.divideAndRemainder(BASE);
            encoded.append(BASE62_ALPHABET.charAt(quotientAndRemainder[1].intValue()));
            value = quotientAndRemainder[0];
        }

        return encoded.isEmpty() ? "0" : encoded.reverse().toString();
    }

    private byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
