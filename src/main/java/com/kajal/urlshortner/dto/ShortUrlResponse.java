package com.kajal.urlshortner.dto;

import java.time.LocalDateTime;

public class ShortUrlResponse {

    private final String code;
    private final String longUrl;
    private final String shortUrl;
    private final long clicks;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final LocalDateTime lastAccessedAt;

    public ShortUrlResponse(
        String code,
        String longUrl,
        String shortUrl,
        long clicks,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime lastAccessedAt
    ) {
        this.code = code;
        this.longUrl = longUrl;
        this.shortUrl = shortUrl;
        this.clicks = clicks;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.lastAccessedAt = lastAccessedAt;
    }

    public String getCode() {
        return code;
    }

    public String getLongUrl() {
        return longUrl;
    }

    public String getShortUrl() {
        return shortUrl;
    }

    public long getClicks() {
        return clicks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getLastAccessedAt() {
        return lastAccessedAt;
    }
}
