package com.sameer.ratelimiterStorageImpl;

import com.sameer.ratelimiterStorage.RateLimitStorage;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Redis based implementation of RateLimitStorage
 * User Redis sorted sets
 */
public class RedisStorage implements RateLimitStorage {

    private final JedisPool jedispool;
    private static final String REDIS_KEY_PREFIX = "ratelimit:";

    public RedisStorage(JedisPool jedispool) {
        this.jedispool = jedispool;
    }

    public RedisStorage(String host, int port) {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(128);
        poolConfig.setMaxIdle(32);
        poolConfig.setMinIdle(8);
        this.jedispool = new JedisPool(poolConfig, host, port);
    }

    @Override
    public void storeRequest(String key, long timestamp, long windowSeconds) {
        try(Jedis jedis = jedispool.getResource()) {
            String redisKey = getRedisKey(key);

            // Add current timestamp as score and member
            jedis.zadd(redisKey, timestamp, String.valueOf(timestamp));

            // Set expiration to windowSeconds + some buffer
            jedis.expire(redisKey, (int) windowSeconds + 10);

            // Clean up old entries outside window
            long windowStart = timestamp - (windowSeconds * 1000);
            jedis.zremrangeByScore(redisKey, 0, windowStart);
        }
    }

    private String getRedisKey(String key) {
        return REDIS_KEY_PREFIX + key;
    }

    @Override
    public long getRequestCount(String key, long windowStartTime) {
        try(Jedis jedis = jedispool.getResource()) {
            String redisKey = getRedisKey(key);

            // Count entries in the time window
            return jedis.zcount(redisKey, windowStartTime, Long.MAX_VALUE);
        }
    }

    @Override
    public List<Long> getRequestTimeStamps(String key) {
        try(Jedis jedis = jedispool.getResource()) {
            String redisKey = getRedisKey(key);
            List<String> members = jedis.zrange(redisKey, 0, -1);
            List<Long> timestamps = new ArrayList<>();
            for(String member : members) {
                try {
                    timestamps.add(Long.parseLong(member));
                } catch (NumberFormatException e) {
                    throw new RuntimeException(e);
                }
            }
            return timestamps;
        }
    }

    @Override
    public void clear(String key) {
        try(Jedis jedis = jedispool.getResource()) {
            String redisKey = getRedisKey(key);
            jedis.del(redisKey);
        }
    }

    public void close() {
        if(jedispool != null && !jedispool.isClosed()) {
            jedispool.close();
        }
    }

}
