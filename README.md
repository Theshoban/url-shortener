# URL Shortener

A Spring Boot REST service for shortening URLs. You POST a long URL, get a short one back, and hitting the short URL redirects you to the original. There's also a basic analytics endpoint to see how many times a link was clicked.

## Getting started

You need Java 17. No need to install Maven — just use the wrapper that's already in the project:

```bash
./mvnw spring-boot:run
```

App runs on `http://localhost:8080`.

---

## Endpoints

### Shorten a URL

**POST** `/api/shorten`

```json
{
  "originalUrl": "https://www.example.com/some/long/path",
  "alias": "mylink"
}
```

`alias` is optional — leave it out and you'll get a random 6-character code. If you provide one, it can be any length.

**Success — 201**
```json
{
  "shortCode": "mylink",
  "originalUrl": "https://www.example.com/some/long/path",
  "shortUrl": "http://localhost:8080/api/mylink"
}
```

**400** if the URL is missing or not a valid http/https URL  
**409** if the alias is already taken

---

### Redirect

**GET** `/api/{shortCode}`

Redirects to the original URL with a 302. Browsers follow it automatically. Use `curl -L` to follow it in the terminal.

**404** if the short code doesn't exist.

---

### List all links

**GET** `/api/urls`

Returns everything that's been shortened so far.

---

### Analytics

**GET** `/api/{shortCode}/stats`

Shows how many times a short link was clicked. You can filter by date range:

```
GET /api/mylink/stats?startDate=2026-03-01&endDate=2026-03-31
```

Both `startDate` and `endDate` are optional — omit either or both to get the full count.

```json
{
  "shortCode": "mylink",
  "shortUrl": "http://localhost:8080/api/mylink",
  "originalUrl": "https://www.example.com/some/long/path",
  "totalClicks": 5,
  "startDate": "2026-03-01",
  "endDate": "2026-03-31"
}
```

**400** if startDate is after endDate  
**404** if the short code doesn't exist

---

## Example usage (curl)

```bash
# Shorten a URL with a random alias
curl -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"originalUrl": "https://www.google.com"}'

# Shorten a URL with a custom alias
curl -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"originalUrl": "https://www.google.com", "alias": "google"}'

# Follow redirect
curl -L http://localhost:8080/api/google

# List all URLs
curl http://localhost:8080/api/urls

# Get all-time stats
curl http://localhost:8080/api/google/stats

# Get stats for a date range
curl "http://localhost:8080/api/google/stats?startDate=2026-03-01&endDate=2026-03-31"
```

---

## Project structure

```
src/main/java/com/example/urlshortener/
├── UrlShortenerApplication.java      # Entry point
├── controller/
│   └── UrlController.java            # REST endpoints
├── service/
│   └── UrlService.java               # Business logic, in-memory store
├── model/
│   ├── ShortenRequest.java           # POST request body
│   ├── UrlEntry.java                 # Stored URL with click tracking
│   ├── AnalyticsResponse.java        # Stats response
│   └── ErrorResponse.java            # Error response
└── exception/
    ├── InvalidUrlException.java
    ├── AliasAlreadyExistsException.java
    └── GlobalExceptionHandler.java   # Central error handling
```

## Notes

- Data is stored **in memory** — it is lost when the application restarts.
- To persist data across restarts, replace the `ConcurrentHashMap` in `UrlService` with a database (e.g. H2, PostgreSQL) via Spring Data JPA.
