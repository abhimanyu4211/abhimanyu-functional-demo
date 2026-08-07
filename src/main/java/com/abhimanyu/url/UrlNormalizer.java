package com.abhimanyu.url;

import org.springframework.stereotype.Component;

import java.net.IDN;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

@Component
public class UrlNormalizer {
    public String normalize(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("URL must not be blank");
        }

        try {
            URI parsed = new URI(input.trim());
            String scheme = normalizeScheme(parsed.getScheme());
            String host = normalizeHost(parsed.getHost());

            if (parsed.getUserInfo() != null) {
                throw new IllegalArgumentException("URLs containing credentials are not allowed");
            }

            int port = normalizePort(scheme, parsed.getPort());
            String path = parsed.getRawPath();
            if (path == null || path.isEmpty()) {
                path = "/";
            }

            String authorityHost = host.contains(":") ? "[" + host + "]" : host;
            StringBuilder normalized = new StringBuilder()
                    .append(scheme)
                    .append("://")
                    .append(authorityHost);
            if (port >= 0) {
                normalized.append(':').append(port);
            }
            normalized.append(path);
            if (parsed.getRawQuery() != null) {
                normalized.append('?').append(parsed.getRawQuery());
            }

            return new URI(normalized.toString()).normalize().toASCIIString();
        } catch (URISyntaxException exception) {
            throw new IllegalArgumentException("URL is not valid", exception);
        }
    }

    private String normalizeScheme(String scheme) {
        if (scheme == null) {
            throw new IllegalArgumentException("URL must include http:// or https://");
        }

        String normalized = scheme.toLowerCase(Locale.ROOT);
        if (!normalized.equals("http") && !normalized.equals("https")) {
            throw new IllegalArgumentException("Only HTTP and HTTPS URLs are allowed");
        }
        return normalized;
    }

    private String normalizeHost(String host) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("URL must include a valid host");
        }

        String normalized = host.toLowerCase(Locale.ROOT);
        return normalized.contains(":") ? normalized : IDN.toASCII(normalized);
    }

    private int normalizePort(String scheme, int port) {
        if ((scheme.equals("http") && port == 80) || (scheme.equals("https") && port == 443)) {
            return -1;
        }
        return port;
    }
}
