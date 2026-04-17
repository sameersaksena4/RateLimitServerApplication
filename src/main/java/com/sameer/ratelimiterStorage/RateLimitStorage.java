package com.sameer.ratelimiterStorage;

import java.util.List;

/**
 * Stores information for rate limiting data
 * Implementations can be in-memory storage, Redis or database
 */
public interface RateLimitStorage {

    /**
     * Stores a request for a user-API combination
     * @param key Unique key for the user-API combination
     * @param timestamp Timestamp of the request
     * @param windowSeconds Time window in seconds
     */
    void storeRequest(String key, long timestamp, long windowSeconds);

    /**
     * Get the count of requests within the time window
     * @param key Unique key for the user-API combination
     * @param windowStartTime Start timeStamp of the window
     * @return Count of requests
     */
    long getRequestCount(String key, long windowStartTime);

    /**
     * Gets all request timestamps for a key
     * @param key Unique key for the user-API combination
     * @return List of timestamps
     */
    List<Long> getRequestTimeStamps(String key);

    /**
     * Clears all requests for a specific key
     * @param key Unique key for the user-API combination
     */
    void clear(String key);
}
