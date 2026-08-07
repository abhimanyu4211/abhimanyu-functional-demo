package com.abhimanyu.url;

import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UrlShortenerServiceTest {
    private static final String USER_ID = "user-123";
    private static final Instant EXPIRATION = Instant.parse("2099-01-01T00:00:00Z");

    private final RepositoryStub repository = new RepositoryStub();
    private final UrlShortenerService service = new UrlShortenerService(
            repository.proxy(),
            new UrlNormalizer(),
            new ShortKeyGenerator()
    );

    @Test
    void reusesAnExistingMappingForTheSameNormalizedUrl() {
        UrlMapping first = service.shorten(
                "HTTPS://EXAMPLE.COM",
                USER_ID,
                EXPIRATION,
                null
        );
        UrlMapping second = service.shorten(
                "https://example.com:443/#fragment",
                USER_ID,
                EXPIRATION,
                null
        );

        assertSame(first, second);
        assertEquals(1, repository.size());
    }

    @Test
    void resolvesKnownKeys() {
        UrlMapping mapping = service.shorten(
                "https://example.com/",
                USER_ID,
                EXPIRATION,
                null
        );

        assertEquals(
                "https://example.com/",
                service.resolve(mapping.getShortKey(), USER_ID)
        );
    }

    @Test
    void rejectsUnknownKeys() {
        assertThrows(
                UrlNotFoundException.class,
                () -> service.resolve("abcdefgh", USER_ID)
        );
    }

    @Test
    void rejectsExpiredKeys() {
        UrlMapping expired = new UrlMapping(
                "abcdefgh",
                "https://example.com/",
                USER_ID,
                Instant.parse("2020-01-01T00:00:00Z")
        );
        repository.save(expired);

        assertThrows(
                UrlExpiredException.class,
                () -> service.resolve("abcdefgh", USER_ID)
        );
    }

    @Test
    void createsAndResolvesCustomAliases() {
        UrlMapping mapping = service.shorten(
                "https://example.com/custom",
                USER_ID,
                EXPIRATION,
                "my-link"
        );

        assertEquals("my-link", mapping.getShortKey());
        assertEquals(
                "https://example.com/custom",
                service.resolve("my-link", USER_ID)
        );
    }

    @Test
    void requiresAUserIdWhenResolvingKeys() {
        assertThrows(
                MissingUserIdException.class,
                () -> service.resolve("abcdefgh", null)
        );
    }

    @Test
    void preventsOtherUsersFromResolvingKeys() {
        UrlMapping mapping = service.shorten(
                "https://example.com/private",
                USER_ID,
                EXPIRATION,
                null
        );

        assertThrows(
                UrlAccessDeniedException.class,
                () -> service.resolve(mapping.getShortKey(), "another-user")
        );
    }

    @Test
    void rejectsCustomAliasesThatAreAlreadyInUse() {
        service.shorten(
                "https://example.com/first",
                USER_ID,
                EXPIRATION,
                "my-link"
        );

        assertThrows(
                CustomAliasConflictException.class,
                () -> service.shorten(
                        "https://example.com/second",
                        USER_ID,
                        EXPIRATION,
                        "my-link"
                )
        );
    }

    private static final class RepositoryStub implements InvocationHandler {
        private final Map<String, UrlMapping> byKey = new HashMap<>();
        private final Map<MappingIdentity, UrlMapping> byIdentity = new HashMap<>();

        UrlMappingRepository proxy() {
            return (UrlMappingRepository) Proxy.newProxyInstance(
                    UrlMappingRepository.class.getClassLoader(),
                    new Class<?>[]{UrlMappingRepository.class},
                    this
            );
        }

        int size() {
            return byKey.size();
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            return switch (method.getName()) {
                case "findByShortKey" -> Optional.ofNullable(byKey.get((String) args[0]));
                case "findByLongUrlAndUserIdAndExpirationTime" ->
                        Optional.ofNullable(byIdentity.get(new MappingIdentity(
                                (String) args[0],
                                (String) args[1],
                                (Instant) args[2]
                        )));
                case "saveAndFlush" -> save((UrlMapping) args[0]);
                default -> throw new UnsupportedOperationException(method.getName());
            };
        }

        private UrlMapping save(UrlMapping mapping) {
            byKey.put(mapping.getShortKey(), mapping);
            byIdentity.put(
                    new MappingIdentity(
                            mapping.getLongUrl(),
                            mapping.getUserId(),
                            mapping.getExpirationTime()
                    ),
                    mapping
            );
            return mapping;
        }
    }

    private record MappingIdentity(String longUrl, String userId, Instant expirationTime) {
    }
}
