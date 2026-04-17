package com.sameer.ratelimiterImpl;

import com.sameer.ratelimiter.RateLimitConfig;
import com.sameer.ratelimiter.RateLimitResult;
import com.sameer.ratelimiter.RateLimiter;
import com.sameer.ratelimiterStorage.RateLimitStorage;

/**
 * Sliding window rate limiter application
 *
 * This implementation uses a sliding window algorithm:
 * - Each request is recorded with its timestamp
 * - The window slides forward with each request
 * - Requests older than the window are automatically discarded
 */
public class SlidingWindowRateLimiter implements RateLimiter {

    private final RateLimitConfig config;
    private final RateLimitStorage storage;

    public SlidingWindowRateLimiter(RateLimitConfig config, RateLimitStorage storage) {
        this.config = config;
        this.storage = storage;
    }

    @Override
    public RateLimitResult checkRateLimit(String userId, String apiPath) {
        long currentTime = System.currentTimeMillis();
        long limit = config.getEffectiveLimit(userId, apiPath);
        long windowSeconds = config.getEffectiveWindowsSeconds(userId, apiPath);
        long windowStartTime = currentTime - (windowSeconds * 1000);

        String key = generateKey(userId, apiPath);

        // Get current request count in the window
        long requestCount = storage.getRequestCount(key, windowStartTime);

        // Check if request is allowed
        boolean isRequestAllowed = requestCount < limit;

        if(isRequestAllowed) {
            // Store the request
            storage.storeRequest(key, currentTime, windowSeconds);
            requestCount++;
        }

        // Calculate reset time (when oldest request in the window expires)
        long resetTime = currentTime + (windowSeconds * 1000);

        return new RateLimitResult(isRequestAllowed, Math.max(0, limit - requestCount), resetTime, limit);
    }

    /**
     * Generates a unique key for the user-API combination
     */
    private String generateKey(String userId, String apiPath) {
        return userId + ":" + apiPath;
    }

    @Override
    public void resetRateLimit(String userId, String apiPath) {
        String key = generateKey(userId, apiPath);
        storage.clear(key);
    }
}
