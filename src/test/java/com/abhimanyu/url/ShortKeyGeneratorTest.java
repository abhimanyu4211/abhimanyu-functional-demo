package com.abhimanyu.url;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShortKeyGeneratorTest {
    private final ShortKeyGenerator generator = new ShortKeyGenerator();

    @Test
    void createsDeterministicUrlSafeKeys() {
        String first = generator.generate("https://example.com/", 0);
        String second = generator.generate("https://example.com/", 0);

        assertEquals(first, second);
        assertEquals(ShortKeyGenerator.INITIAL_KEY_LENGTH, first.length());
        assertTrue(first.matches("[A-Za-z0-9]+"));
    }

    @Test
    void extendsTheKeyWhenResolvingPrefixCollisions() {
        String initial = generator.generate("https://example.com/", 0);
        String extended = generator.generate("https://example.com/", 1);

        assertEquals(initial, extended.substring(0, initial.length()));
        assertNotEquals(initial, extended);
    }
}
