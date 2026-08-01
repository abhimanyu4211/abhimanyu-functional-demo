package com.abhimanyu;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppTest {
    @Test
    void returnsHelloWorldGreeting() {
        assertEquals("Hello, World!", App.greeting());
    }
}
