package com.abhimanyu.url;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@Validated
@RequestMapping
public class UrlController {
    private final UrlShortenerService service;
    private final CreateUrlRateLimiter rateLimiter;

    public UrlController(
            UrlShortenerService service,
            CreateUrlRateLimiter rateLimiter
    ) {
        this.service = service;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/api/urls")
    public ResponseEntity<ShortUrlResponse> create(
            @RequestHeader("X-User-Id")
            @NotBlank(message = "X-User-Id must not be blank")
            @Size(max = 128, message = "X-User-Id must not exceed 128 characters")
            String userId,
            @Valid @RequestBody CreateShortUrlRequest request
    ) {
        rateLimiter.checkLimit(userId.trim());
        UrlMapping mapping = service.shorten(
                request.url(),
                userId,
                request.expirationTime(),
                request.customAlias()
        );
        String shortUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/{shortKey}")
                .buildAndExpand(mapping.getShortKey())
                .toUriString();

        var response = new ShortUrlResponse(
                mapping.getShortKey(),
                shortUrl,
                mapping.getLongUrl(),
                mapping.getUserId(),
                mapping.getExpirationTime()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{shortKey:[A-Za-z0-9_-]{4,43}}")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortKey,
            @RequestHeader(value = "X-User-Id", required = false) String userId
    ) {
        URI destination = URI.create(service.resolve(shortKey, userId));
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(destination)
                .build();
    }
}
