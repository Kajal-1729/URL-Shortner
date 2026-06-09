package com.kajal.urlshortner.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class CreateShortUrlRequest {

    @NotBlank(message = "Long URL is required.")
    private String longUrl;

    @Size(min = 3, max = 32, message = "Custom alias must be 3 to 32 characters.")
    @Pattern(
        regexp = "^[A-Za-z0-9_-]*$",
        message = "Custom alias may contain letters, numbers, underscores, and hyphens only."
    )
    private String customAlias;

    public String getLongUrl() {
        return longUrl;
    }

    public void setLongUrl(String longUrl) {
        this.longUrl = longUrl;
    }

    public String getCustomAlias() {
        return customAlias;
    }

    public void setCustomAlias(String customAlias) {
        if (customAlias == null || customAlias.trim().isEmpty()) {
            this.customAlias = null;
            return;
        }

        this.customAlias = customAlias.trim();
    }
}
