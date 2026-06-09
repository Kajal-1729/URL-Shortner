# High-Level Design: URL Shortner

## 1. Objective

Build a Spring Boot URL shortener that converts long HTTP/HTTPS URLs into compact short links, redirects users to the original URLs, and stores basic analytics such as click count and last accessed time.

## 2. Scope

### In Scope

- Create short URLs with generated codes.
- Create short URLs with optional custom aliases.
- Redirect short links to original long URLs.
- Track total clicks and last accessed time.
- List, inspect, and delete short URLs.
- Provide a REST API and a lightweight static web UI.
- Store data in H2 using Spring Data JPA.

### Out of Scope

- User login and role-based access.
- Link expiration.
- Distributed deployment.
- Rate limiting and abuse detection.
- Malware scanning.
- Advanced analytics such as device, region, or referrer reports.

## 3. Architecture

```mermaid
flowchart LR
  User["Browser / API Client"] --> Spring["Spring Boot Application"]
  Spring --> StaticUI["Static UI"]
  Spring --> Controller["REST Controllers"]
  Controller --> Service["URL Shortening Service"]
  Service --> Repository["Spring Data JPA Repository"]
  Repository --> DB["H2 Database"]
```

## 4. Components

### Static Web UI

Served from `src/main/resources/static`. It allows a user to shorten URLs, copy generated links, refresh recent links, and delete links.

### REST Controllers

Controllers expose API and redirect routes:

- `UrlController`: create, list, get stats, delete.
- `RedirectController`: redirect short-code requests.
- `GlobalExceptionHandler`: maps exceptions to consistent JSON errors.

### Service Layer

`UrlShorteningService` owns business rules:

- Validate long URLs.
- Validate and reserve custom aliases.
- Generate unique random short codes.
- Resolve redirect targets.
- Increment click counts.

### Persistence Layer

`ShortUrlRepository` extends `JpaRepository` and persists `ShortUrl` entities to H2.

## 5. Data Flow

### Create Short URL

```mermaid
sequenceDiagram
  participant Client
  participant Controller
  participant Service
  participant Repository
  participant DB

  Client->>Controller: POST /api/v1/urls
  Controller->>Service: createShortUrl(request)
  Service->>Service: validate URL and alias
  Service->>Repository: existsByCode(code)
  Service->>Repository: save(shortUrl)
  Repository->>DB: INSERT short_urls
  DB-->>Repository: persisted row
  Repository-->>Service: entity
  Service-->>Controller: ShortUrlResponse
  Controller-->>Client: 201 Created
```

### Redirect

```mermaid
sequenceDiagram
  participant Browser
  participant RedirectController
  participant Service
  participant Repository
  participant DB

  Browser->>RedirectController: GET /{code}
  RedirectController->>Service: resolveRedirect(code)
  Service->>Repository: findByCode(code)
  Repository->>DB: SELECT short_urls
  Service->>Service: increment clicks
  Repository->>DB: UPDATE click fields
  Service-->>RedirectController: longUrl
  RedirectController-->>Browser: 302 Found
```

## 6. Database

Primary table: `short_urls`

| Column | Purpose |
| --- | --- |
| `id` | Primary key |
| `code` | Unique short code or custom alias |
| `long_url` | Destination URL |
| `clicks` | Number of redirects |
| `created_at` | Creation timestamp |
| `updated_at` | Last update timestamp |
| `last_accessed_at` | Last redirect timestamp |

## 7. Scalability Path

For production, this design can evolve by:

- Replacing H2 with PostgreSQL or MySQL.
- Adding Redis for redirect lookups.
- Sending click events to a queue for asynchronous analytics.
- Adding API rate limiting.
- Running multiple Spring Boot instances behind a load balancer.
- Adding a unique database constraint on `code`, already represented in the entity.

## 8. Security Considerations

- Only `http` and `https` URLs are accepted.
- Custom aliases allow only letters, numbers, underscores, and hyphens.
- Management APIs are unauthenticated for local/demo use only.
- Production should add authentication, HTTPS, rate limiting, and suspicious URL scanning.
