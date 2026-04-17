package com.sameer.ratelimiter;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration for rate limiting
 * Contains default limits, per API limits and per user-API limits
 */
public class RateLimitConfig {

    private long defaultLimit;
    private long defaultWindowSeconds;
    private Map<String, Long> apiLimits; // API path limit
    private Map<String, Long> apiWindowSeconds; // API path window in seconds
    private Map<String, Map<String, Long>> userAPILimits; // user-API limit
    private Map<String, Map<String, Long>> userAPIWindowSeconds; // user-API window in seconds

    public RateLimitConfig() {
        this.defaultLimit = 100;
        this.defaultWindowSeconds = 60;
        this.apiLimits = new HashMap<>();
        this.apiWindowSeconds = new HashMap<>();
        this.userAPILimits = new HashMap<>();
        this.userAPIWindowSeconds = new HashMap<>();
    }

    public long getDefaultLimit() {
        return defaultLimit;
    }

    public void setDefaultLimit(long defaultLimit) {
        this.defaultLimit = defaultLimit;
    }

    public long getDefaultWindowSeconds() {
        return defaultWindowSeconds;
    }

    public void setDefaultWindowSeconds(long defaultWindowSeconds) {
        this.defaultWindowSeconds = defaultWindowSeconds;
    }

    public Map<String, Long> getApiLimits() {
        return apiLimits;
    }

    public void setApiLimits(Map<String, Long> apiLimits) {
        this.apiLimits = apiLimits;
    }

    public Map<String, Long> getApiWindowSeconds() {
        return apiWindowSeconds;
    }

    public void setApiWindowSeconds(Map<String, Long> apiWindowSeconds) {
        this.apiWindowSeconds = apiWindowSeconds;
    }

    public Map<String, Map<String, Long>> getUserAPILimits() {
        return userAPILimits;
    }

    public void setUserAPILimits(Map<String, Map<String, Long>> userAPILimits) {
        this.userAPILimits = userAPILimits;
    }

    public Map<String, Map<String, Long>> getUserAPIWindowSeconds() {
        return userAPIWindowSeconds;
    }

    public void setUserAPIWindowSeconds(Map<String, Map<String, Long>> userAPIWindowSeconds) {
        this.userAPIWindowSeconds = userAPIWindowSeconds;
    }

    /**
     * Sets a rate limit for a specific API path
     */
    public void setAPILimit(String apiPath, long limit) {
        this.apiLimits.put(apiPath, limit);
    }

    /**
     * Sets a rate limit for a specific user-API combination
     */
    public void setUserAPILimit(String userId, String apiPath, long limit) {
        this.userAPILimits.computeIfAbsent(userId, k->new HashMap<>()).put(apiPath, limit);
    }

    /**
     * Get the effective rate limit for a user-API combination
     * Priority : user-API limit > API limit > default limit
     */
    public long getEffectiveLimit(String userId, String apiPath) {
        // Check user-API specific limit first
        if(userAPILimits.containsKey(userId) && userAPILimits.get(userId).containsKey(apiPath)) {
            return userAPILimits.get(userId).get(apiPath);
        }
        // Check API specific limit
        if(apiLimits.containsKey(apiPath)) {
            return apiLimits.get(apiPath);
        }
        // Return default limit
        return defaultLimit;
    }

    /**
     * Get the effective window in seconds for a user-API combination
     * Priority : user-API window > API window > default window
     */
    public long getEffectiveWindowsSeconds(String userId, String apiPath) {
        // Check user-API specific window first
        if(userAPIWindowSeconds.containsKey(userId) && userAPIWindowSeconds.get(userId).containsKey(apiPath)) {
            return userAPIWindowSeconds.get(userId).get(apiPath);
        }
        // Check API specific window
        if(apiWindowSeconds.containsKey(apiPath)) {
            return apiWindowSeconds.get(apiPath);
        }
        // Return default window
        return defaultWindowSeconds;
    }

}
