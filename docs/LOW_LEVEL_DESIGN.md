# Low-Level Design: URL Shortner

## 1. Runtime

- Language: Java 11
- Framework: Spring Boot 2.7.18
- Build Tool: Maven
- Database: H2
- Persistence: Spring Data JPA
- Entry Point: `UrlShortnerApplication`

## 2. Package Structure

```text
com.kajal.urlshortner
  config
  controller
  dto
  entity
  exception
  repository
  service
```

## 3. Classes

### `UrlShortnerApplication`

Starts the Spring Boot application and enables configuration property scanning.

### `ShortUrlProperties`

Maps application settings from `application.yml`.

| Property | Default | Purpose |
| --- | --- | --- |
| `app.short-url.base-url` | `http://localhost:8080` | Prefix for generated short URLs |
| `app.short-url.code-length` | `7` | Generated code length |
| `app.short-url.max-generation-attempts` | `10` | Collision retry limit |

### `UrlController`

Base path: `/api/v1/urls`

| Method | Path | Action |
| --- | --- | --- |
| `POST` | `/api/v1/urls` | Create short URL |
| `GET` | `/api/v1/urls` | List URLs |
| `GET` | `/api/v1/urls/{code}` | Get stats |
| `DELETE` | `/api/v1/urls/{code}` | Delete URL |

### `RedirectController`

| Method | Path | Action |
| --- | --- | --- |
| `GET` | `/{code}` | Redirect to original URL |

The route uses regex `[A-Za-z0-9_-]+` so static files like `/app.js` are not treated as short codes.

### `UrlShorteningService`

Main business service.

| Method | Responsibility |
| --- | --- |
| `createShortUrl` | Validate, generate/reserve code, persist entity |
| `listUrls` | Return URLs newest first |
| `getStats` | Return one URL's metadata |
| `resolveRedirect` | Increment clicks and return long URL |
| `delete` | Delete a short URL |

### `ShortUrlRepository`

Extends `JpaRepository<ShortUrl, Long>`.

Custom methods:

- `Optional<ShortUrl> findByCode(String code)`
- `boolean existsByCode(String code)`
- `void deleteByCode(String code)`

### `GlobalExceptionHandler`

Maps domain and validation exceptions to JSON API errors.

## 4. Entity Design

### `ShortUrl`

| Field | Type | Constraint |
| --- | --- | --- |
| `id` | `Long` | Primary key |
| `code` | `String` | Required, unique |
| `longUrl` | `String` | Required, LOB |
| `clicks` | `long` | Required |
| `createdAt` | `LocalDateTime` | Required |
| `updatedAt` | `LocalDateTime` | Required |
| `lastAccessedAt` | `LocalDateTime` | Optional |

Lifecycle callbacks:

- `@PrePersist`: sets `createdAt` and `updatedAt`.
- `@PreUpdate`: updates `updatedAt`.

## 5. DTOs

### `CreateShortUrlRequest`

```json
{
  "longUrl": "https://example.com/articles/spring-boot",
  "customAlias": "spring"
}
```

Validation:

- `longUrl` is required.
- `customAlias` is optional.
- `customAlias` must be 3 to 32 characters when present.
- `customAlias` can contain only letters, numbers, `_`, and `-`.

### `ShortUrlResponse`

```json
{
  "code": "spring",
  "longUrl": "https://example.com/articles/spring-boot",
  "shortUrl": "http://localhost:8080/spring",
  "clicks": 0,
  "createdAt": "2026-06-09T22:00:00",
  "updatedAt": "2026-06-09T22:00:00",
  "lastAccessedAt": null
}
```

### `ErrorResponse`

```json
{
  "code": "INVALID_URL",
  "message": "Only http and https URLs are supported.",
  "details": null,
  "timestamp": "2026-06-09T22:00:00"
}
```

## 6. Validation Rules

### Long URL

- Must be present.
- Must be an absolute URI.
- Must have a host.
- Scheme must be `http` or `https`.

### Short Code

Generated code:

- Uses a 62-character alphabet: digits, lowercase letters, uppercase letters.
- Uses `SecureRandom`.
- Retries on collisions up to the configured attempt limit.

Custom alias:

- Must pass Bean Validation rules.
- Must not already exist in the repository.

## 7. Error Handling

| Exception | HTTP Status | Error Code |
| --- | --- | --- |
| `ShortUrlNotFoundException` | `404` | `SHORT_URL_NOT_FOUND` |
| `AliasAlreadyExistsException` | `409` | `ALIAS_ALREADY_EXISTS` |
| `InvalidUrlException` | `400` | `INVALID_URL` |
| `ShortCodeGenerationException` | `503` | `SHORT_CODE_GENERATION_FAILED` |
| `MethodArgumentNotValidException` | `400` | `VALIDATION_FAILED` |
| `Exception` | `500` | `INTERNAL_SERVER_ERROR` |

## 8. Configuration

`src/main/resources/application.yml`

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:h2:file:./data/url-shortner-db
  jpa:
    hibernate:
      ddl-auto: update

app:
  short-url:
    base-url: http://localhost:8080
```

## 9. Testing

`UrlShorteningServiceTest` covers:

- Creating short URLs with custom aliases.
- Rejecting duplicate aliases.
- Rejecting unsupported URL schemes.
- Redirect click counting.

Run tests with:

```bash
mvn test
```
