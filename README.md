# URL Shortner

A Java Spring Boot URL shortener with REST APIs, a simple web UI, H2 database persistence, and design documentation.

## Tech Stack

- Java 11
- Spring Boot 2.7.18
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 Database
- Maven

## Features

- Create short URLs from long HTTP or HTTPS URLs.
- Optionally choose a custom alias.
- Redirect short codes to the original URL.
- Track click count and last accessed time.
- List, inspect, and delete shortened URLs.
- Browser UI served from Spring Boot static resources.
- HLD and LLD documents under `docs/`.

## Run Locally

Install Maven, then run:

```bash
mvn spring-boot:run
```

Open:

```text
http://localhost:8080
```

The H2 console is available at:

```text
http://localhost:8080/h2-console
```

Use these H2 settings:

```text
JDBC URL: jdbc:h2:file:./data/url-shortner-db
User Name: sa
Password:
```

## Test

```bash
mvn test
```

## Deploy on Render

This project is Render-ready with Docker because Render supports Java through Docker images.

1. Push this repository to GitHub.
2. In Render, create a new Blueprint or Web Service from `https://github.com/Kajal-1729/URL-Shortner`.
3. Use the included `render.yaml`, or choose Docker manually.
4. After Render creates the service, set `PUBLIC_BASE_URL` to the generated `https://...onrender.com` URL if it is not already picked up from `RENDER_EXTERNAL_URL`.

The app listens on Render's `$PORT` automatically.

## API Endpoints

### Create Short URL

```http
POST /api/v1/urls
Content-Type: application/json

{
  "longUrl": "https://example.com/articles/spring-boot",
  "customAlias": "spring"
}
```

`customAlias` is optional.

### List URLs

```http
GET /api/v1/urls
```

### Get URL Stats

```http
GET /api/v1/urls/{code}
```

### Delete URL

```http
DELETE /api/v1/urls/{code}
```

### Redirect

```http
GET /{code}
```

## Project Structure

```text
docs/
  HIGH_LEVEL_DESIGN.md
  LOW_LEVEL_DESIGN.md
src/
  main/
    java/com/kajal/urlshortner/
      UrlShortnerApplication.java
      config/
      controller/
      dto/
      entity/
      exception/
      repository/
      service/
    resources/
      application.yml
      static/
  test/
    java/com/kajal/urlshortner/
```
