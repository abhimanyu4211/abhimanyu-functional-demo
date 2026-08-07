package com.abhimanyu.url;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
public class UrlShortenerService {
    private static final int MAX_COLLISION_ATTEMPTS = 16;
    private static final Set<String> RESERVED_ALIASES = Set.of("api", "actuator");

    private final UrlMappingRepository repository;
    private final UrlNormalizer normalizer;
    private final ShortKeyGenerator keyGenerator;

    public UrlShortenerService(
            UrlMappingRepository repository,
            UrlNormalizer normalizer,
            ShortKeyGenerator keyGenerator
    ) {
        this.repository = repository;
        this.normalizer = normalizer;
        this.keyGenerator = keyGenerator;
    }

    public UrlMapping shorten(
            String longUrl,
            String userId,
            Instant expirationTime,
            String customAlias
    ) {
        String normalizedUrl = normalizer.normalize(longUrl);
        String normalizedUserId = userId.trim();

        if (customAlias != null) {
            return createCustomMapping(
                    normalizedUrl,
                    normalizedUserId,
                    expirationTime,
                    customAlias
            );
        }

        return repository.findByLongUrlAndUserIdAndExpirationTime(
                        normalizedUrl,
                        normalizedUserId,
                        expirationTime
                )
                .orElseGet(() -> createMapping(
                        normalizedUrl,
                        normalizedUserId,
                        expirationTime
                ));
    }

    public String resolve(String shortKey, String userId) {
        if (userId == null || userId.isBlank()) {
            throw new MissingUserIdException();
        }

        UrlMapping mapping = repository.findByShortKey(shortKey)
                .orElseThrow(() -> new UrlNotFoundException(shortKey));

        if (!Objects.equals(mapping.getUserId(), userId.trim())) {
            throw new UrlAccessDeniedException();
        }

        if (mapping.getExpirationTime() == null
                || !mapping.getExpirationTime().isAfter(Instant.now())) {
            throw new UrlExpiredException(shortKey);
        }
        return mapping.getLongUrl();
    }

    private UrlMapping createMapping(
            String normalizedUrl,
            String userId,
            Instant expirationTime
    ) {
        String hashInput = normalizedUrl + '\0' + userId + '\0' + expirationTime;

        for (int attempt = 0; attempt < MAX_COLLISION_ATTEMPTS; attempt++) {
            String shortKey = keyGenerator.generate(hashInput, attempt);
            var existingKey = repository.findByShortKey(shortKey);

            if (existingKey.isPresent()) {
                if (representsSameRequest(
                        existingKey.get(),
                        normalizedUrl,
                        userId,
                        expirationTime
                )) {
                    return existingKey.get();
                }
                continue;
            }

            try {
                return repository.saveAndFlush(
                        new UrlMapping(shortKey, normalizedUrl, userId, expirationTime)
                );
            } catch (DataIntegrityViolationException exception) {
                var existingUrl = repository.findByLongUrlAndUserIdAndExpirationTime(
                        normalizedUrl,
                        userId,
                        expirationTime
                );
                if (existingUrl.isPresent()) {
                    return existingUrl.get();
                }
            }
        }

        throw new IllegalStateException("Unable to generate a unique short key");
    }

    private UrlMapping createCustomMapping(
            String normalizedUrl,
            String userId,
            Instant expirationTime,
            String customAlias
    ) {
        if (RESERVED_ALIASES.contains(customAlias.toLowerCase(Locale.ROOT))) {
            throw new CustomAliasConflictException(customAlias);
        }

        var existing = repository.findByShortKey(customAlias);
        if (existing.isPresent()) {
            if (representsSameRequest(
                    existing.get(),
                    normalizedUrl,
                    userId,
                    expirationTime
            )) {
                return existing.get();
            }
            throw new CustomAliasConflictException(customAlias);
        }

        try {
            return repository.saveAndFlush(
                    new UrlMapping(customAlias, normalizedUrl, userId, expirationTime)
            );
        } catch (DataIntegrityViolationException exception) {
            throw new CustomAliasConflictException(customAlias);
        }
    }

    private boolean representsSameRequest(
            UrlMapping mapping,
            String normalizedUrl,
            String userId,
            Instant expirationTime
    ) {
        return mapping.getLongUrl().equals(normalizedUrl)
                && Objects.equals(mapping.getUserId(), userId)
                && Objects.equals(mapping.getExpirationTime(), expirationTime);
    }
}
