package io.github.hiroki1218.mijika.entity;

import java.time.OffsetDateTime;

public class Link {

    private Long id;
    private String originalUrl;
    private String shortCode;
    private String statsToken;
    private OffsetDateTime createdAt;

    public Long getId() {
        return this.id;
    }

    public String getOriginalUrl() {
        return this.originalUrl;
    }

    public String getShortCode() {
        return this.shortCode;
    }

    public String getStatsToken() {
        return this.statsToken;
    }

    public OffsetDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public void setStatsToken(String statsToken) {
        this.statsToken = statsToken;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
