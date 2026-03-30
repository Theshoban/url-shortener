package com.example.urlshortener.controller;

import com.example.urlshortener.model.AnalyticsResponse;
import com.example.urlshortener.model.ErrorResponse;
import com.example.urlshortener.model.ShortenRequest;
import com.example.urlshortener.model.UrlEntry;
import com.example.urlshortener.service.UrlService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping("/shorten")
    public ResponseEntity<?> shorten(@RequestBody ShortenRequest request) {
        if (request.getOriginalUrl() == null || request.getOriginalUrl().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("originalUrl must not be empty"));
        }
        UrlEntry entry = urlService.shortenUrl(request.getOriginalUrl(), request.getAlias());
        return ResponseEntity.status(HttpStatus.CREATED).body(entry);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<?> redirect(@PathVariable String shortCode) {
        Optional<UrlEntry> entry = urlService.resolve(shortCode);
        if (entry.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("No URL found for short code: " + shortCode));
        }
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(entry.get().getOriginalUrl()))
                .build();
    }

    @GetMapping("/urls")
    public ResponseEntity<List<UrlEntry>> getAllUrls() {
        return ResponseEntity.ok(urlService.getAllUrls());
    }

    @GetMapping("/{shortCode}/stats")
    public ResponseEntity<?> getStats(
            @PathVariable String shortCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("startDate must not be after endDate"));
        }

        Optional<AnalyticsResponse> stats = urlService.getAnalytics(shortCode, startDate, endDate);
        if (stats.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("No URL found for short code: " + shortCode));
        }
        return ResponseEntity.ok(stats.get());
    }
}

