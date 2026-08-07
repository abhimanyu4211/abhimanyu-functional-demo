package com.abhimanyu;

import com.abhimanyu.url.UrlNormalizer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppTest {
    private final UrlNormalizer normalizer = new UrlNormalizer();

    @Test
    void normalizesHttpUrlsBeforeShortening() {
        String normalized = normalizer.normalize(
                " HTTPS://Example.COM:443/a/../docs?source=demo#section "
        );

        assertEquals("https://example.com/docs?source=demo", normalized);
    }

    @Test
    void rejectsUnsupportedSchemes() {
        assertThrows(
                IllegalArgumentException.class,
                () -> normalizer.normalize("ftp://example.com/file")
        );
    }

    @Test
    void preservesExistingPercentEncoding() {
        String normalized = normalizer.normalize(
                "http://example.org:80/products/./new?ref=summer%20sale"
        );

        assertEquals(
                "http://example.org/products/new?ref=summer%20sale",
                normalized
        );
    }

    @Test
    void rejectsUrlsContainingCredentials() {
        assertThrows(
                IllegalArgumentException.class,
                () -> normalizer.normalize("https://user:password@example.com/")
        );
    }
}
