package com.sameer;

import com.sameer.interceptor.RateLimitInterceptor;
import com.sameer.ratelimiter.RateLimitConfig;
import com.sameer.ratelimiter.RateLimiter;
import com.sameer.ratelimiterImpl.SlidingWindowRateLimiter;
import com.sameer.ratelimiterStorage.RateLimitStorage;
import com.sameer.ratelimiterStorageImpl.RedisStorage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class RateLimiterApplication implements WebMvcConfigurer {

    public static void main(String[] args) {
        SpringApplication.run(RateLimiterApplication.class);
    }

    @Bean
    public RateLimiter rateLimiter() {
        RateLimitConfig config = new RateLimitConfig();
        // Set default limits
        config.setDefaultLimit(100);
        config.setDefaultWindowSeconds(60);

        // Set API-specific limits
        config.setAPILimit("/api/v1/developers", 100);
        config.setAPILimit("/api/v1/organizations", 200);

        // Set user-API specific limits (as per requirements)
        config.setUserAPILimit("User1", "/api/v1/developers", 100);
        config.setUserAPILimit("User2", "/api/v1/developers", 50);
        config.setUserAPILimit("User1", "/api/v1/organizations", 100);
        config.setUserAPILimit("User2", "/api/v1/organizations", 500);

        RateLimitStorage storage = new RedisStorage("localhost", 6379);

        return new SlidingWindowRateLimiter(config, storage);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new RateLimitInterceptor(rateLimiter())).addPathPatterns("/api/**");
    }

}
