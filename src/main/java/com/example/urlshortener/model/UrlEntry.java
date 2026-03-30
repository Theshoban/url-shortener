package com.example.urlshortener.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UrlEntry {

    private String shortCode;
    private String originalUrl;
    private String shortUrl;
    private final List<LocalDate> clickDates = new ArrayList<>();

    public UrlEntry() {}

    public UrlEntry(String shortCode, String originalUrl, String shortUrl) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.shortUrl = shortUrl;
    }

    public void recordClick() {
        clickDates.add(LocalDate.now());
    }

    public List<LocalDate> getClickDates() {
        return clickDates;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getShortUrl() {
        return shortUrl;
    }
}
