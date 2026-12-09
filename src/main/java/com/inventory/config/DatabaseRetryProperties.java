package com.inventory.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings for bounded database startup retries.
 * Not wired into application startup yet — prepared for the live demo.
 */
@ConfigurationProperties(prefix = "inventory.db-retry")
public class DatabaseRetryProperties {

    /** Maximum connection attempts during startup (inclusive of the first try). */
    private int maxAttempts = 10;

    /** Delay between attempts in milliseconds. */
    private long delayMs = 2000L;

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public long getDelayMs() {
        return delayMs;
    }

    public void setDelayMs(long delayMs) {
        this.delayMs = delayMs;
    }
}
