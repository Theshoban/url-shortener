package com.example.urlshortener.service;

import com.example.urlshortener.exception.AliasAlreadyExistsException;
import com.example.urlshortener.exception.InvalidUrlException;
import com.example.urlshortener.model.AnalyticsResponse;
import com.example.urlshortener.model.UrlEntry;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UrlService {

    private final Map<String, UrlEntry> urlStore = new ConcurrentHashMap<>();

    private static final String BASE_URL = "http://localhost:8080/api/";

    public UrlEntry shortenUrl(String originalUrl, String alias) {
        validateUrl(originalUrl);

        String shortCode;
        if (alias != null && !alias.isBlank()) {
            shortCode = alias.trim();
            if (urlStore.containsKey(shortCode)) {
                throw new AliasAlreadyExistsException(
                        "Alias '" + shortCode + "' is already in use. Please choose a different alias.");
            }
        } else {
            do {
                shortCode = UUID.randomUUID().toString().replace("-", "").substring(0, 6);
            } while (urlStore.containsKey(shortCode));
        }

        String shortUrl = BASE_URL + shortCode;
        UrlEntry entry = new UrlEntry(shortCode, originalUrl, shortUrl);
        urlStore.put(shortCode, entry);
        return entry;
    }

    public Optional<UrlEntry> resolve(String shortCode) {
        UrlEntry entry = urlStore.get(shortCode);
        if (entry != null) {
            entry.recordClick();
        }
        return Optional.ofNullable(entry);
    }

    public List<UrlEntry> getAllUrls() {
        return new ArrayList<>(urlStore.values());
    }

    public Optional<AnalyticsResponse> getAnalytics(String shortCode, LocalDate startDate, LocalDate endDate) {
        UrlEntry entry = urlStore.get(shortCode);
        if (entry == null) {
            return Optional.empty();
        }

        long clicks = entry.getClickDates().stream()
                .filter(date -> (startDate == null || !date.isBefore(startDate))
                        && (endDate == null || !date.isAfter(endDate)))
                .count();

        return Optional.of(new AnalyticsResponse(
                entry.getShortCode(),
                entry.getShortUrl(),
                entry.getOriginalUrl(),
                clicks,
                startDate != null ? startDate.toString() : null,
                endDate   != null ? endDate.toString()   : null
        ));
    }

    private void validateUrl(String url) {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                throw new InvalidUrlException("Invalid URL: must start with http:// or https://");
            }
            if (uri.getHost() == null || uri.getHost().isBlank()) {
                throw new InvalidUrlException("Invalid URL: host is missing");
            }
        } catch (URISyntaxException e) {
            throw new InvalidUrlException("Invalid URL format: " + e.getMessage());
        }
    }
}
