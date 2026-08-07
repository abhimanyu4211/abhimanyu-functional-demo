package com.abhimanyu.url;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {
    Optional<UrlMapping> findByShortKey(String shortKey);

    Optional<UrlMapping> findByLongUrlAndUserIdAndExpirationTime(
            String longUrl,
            String userId,
            Instant expirationTime
    );
}
