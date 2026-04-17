package com.sameer.ratelimiter;

/**
 * Represents the result of a rate limit check
 */
public class RateLimitResult {

    private final boolean isAllowed;
    private final long remainingRequests;
    private final long resetTime;
    private final long limit;


    public RateLimitResult(boolean isAllowed, long remainingRequests, long resetTime, long limit) {
        this.isAllowed = isAllowed;
        this.remainingRequests = remainingRequests;
        this.resetTime = resetTime;
        this.limit = limit;
    }

    public boolean isAllowed() {
        return isAllowed;
    }

    public long getRemainingRequests() {
        return remainingRequests;
    }

    public long getResetTime() {
        return resetTime;
    }

    public long getLimit() {
        return limit;
    }

    @Override
    public String toString() {
        return "RateLimitResult{" +
                "isAllowed=" + isAllowed +
                ", remainingRequests=" + remainingRequests +
                ", resetTime=" + resetTime +
                ", limit=" + limit +
                '}';
    }
}
