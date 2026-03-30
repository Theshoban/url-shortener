package com.example.urlshortener.model;

public class AnalyticsResponse {

    private String shortCode;
    private String shortUrl;
    private String originalUrl;
    private long totalClicks;
    private String startDate;
    private String endDate;

    public AnalyticsResponse(String shortCode, String shortUrl, String originalUrl,
                              long totalClicks, String startDate, String endDate) {
        this.shortCode = shortCode;
        this.shortUrl = shortUrl;
        this.originalUrl = originalUrl;
        this.totalClicks = totalClicks;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getShortCode() { return shortCode; }
    public String getShortUrl() { return shortUrl; }
    public String getOriginalUrl() { return originalUrl; }
    public long getTotalClicks() { return totalClicks; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
}
