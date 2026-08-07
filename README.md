# URL Shortener

A Spring Boot URL shortener backed by PostgreSQL.

## Start PostgreSQL

```shell
docker compose up -d
```

## Run the application

```shell
./mvnw spring-boot:run
```

If the Maven wrapper is unavailable, use `mvn spring-boot:run`.

## Create a short URL

```shell
curl -X POST http://localhost:8080/api/urls \
  -H 'Content-Type: application/json' \
  -H 'X-User-Id: user-123' \
  -d '{
    "url":"https://example.com/a/../docs?source=demo#section",
    "expirationTime":"2099-01-01T00:00:00Z",
    "customAlias":"docs-demo"
  }'
```

Example response:

```json
{
  "shortKey": "docs-demo",
  "shortUrl": "http://localhost:8080/docs-demo",
  "longUrl": "https://example.com/docs?source=demo",
  "userId": "user-123",
  "expirationTime": "2099-01-01T00:00:00Z"
}
```

The service trims input, accepts only HTTP(S), normalizes the host, path, and
default ports, strips fragments, hashes the normalized URL with SHA-256, and
encodes the key with Base62. The user ID comes from the required `X-User-Id`
header, and `expirationTime` is a required future ISO-8601 timestamp.
`customAlias` is optional and accepts 4-43 letters, numbers, underscores, or
hyphens. If omitted, the service generates a Base62 key.

Create requests are limited per user to 10 requests per 60 seconds by default.
Configure this with `RATE_LIMIT_REQUESTS` and `RATE_LIMIT_WINDOW_SECONDS`.

## Resolve a short URL

```shell
curl -i http://localhost:8080/docs-demo \
  -H 'X-User-Id: user-123'
```

A known key returns `302 Found` with the original URL in the `Location` header.
The `X-User-Id` must match the user that created the link. A missing user header
returns `401 Unauthorized`, a different user returns `403 Forbidden`, and an
expired key returns `410 Gone`.

## Run tests

```shell
mvn test
```