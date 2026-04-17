package com.sameer.ratelimiter;

/**
 * Core interface for rate limiting functionality
 */
public interface RateLimiter {

    /**
     * Checks if a request should be allowed based on rate limiting rules
     *
     * @param userId The identifier of the user making the request
     * @param apiPath The API endpoint path being accessed
     * @return RateLimitResult containing whether the request is allowed, remaining requests, reset time and the limit
     */
    RateLimitResult checkRateLimit(String userId, String apiPath);

    /**
     * Resets the rate limit for a specific user and API combination
     * @param userId The identifier of the user
     * @param apiPath The API endpoint path
     */
    void resetRateLimit(String userId, String apiPath);
}
