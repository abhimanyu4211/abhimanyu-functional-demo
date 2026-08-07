package com.abhimanyu.url;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(
        name = "url_mappings",
        uniqueConstraints =
                @UniqueConstraint(name = "uk_url_mappings_short_key", columnNames = "short_key")
)
public class UrlMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "short_key", nullable = false, length = 43)
    private String shortKey;

    @Column(name = "long_url", nullable = false, length = 4096)
    private String longUrl;

    @Column(name = "user_id", length = 128)
    private String userId;

    @Column(name = "expiration_time")
    private Instant expirationTime;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected UrlMapping() {
    }

    public UrlMapping(String shortKey, String longUrl, String userId, Instant expirationTime) {
        this.shortKey = shortKey;
        this.longUrl = longUrl;
        this.userId = userId;
        this.expirationTime = expirationTime;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getShortKey() {
        return shortKey;
    }

    public String getLongUrl() {
        return longUrl;
    }

    public String getUserId() {
        return userId;
    }

    public Instant getExpirationTime() {
        return expirationTime;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
