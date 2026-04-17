package com.sameer.interceptor;

import com.sameer.ratelimiter.RateLimitResult;
import com.sameer.ratelimiter.RateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;

public class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimiter rateLimiter;

    public RateLimitInterceptor(RateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String userId = request.getHeader("X-User-Id");
        String apiPath = request.getRequestURI();

        RateLimitResult result = rateLimiter.checkRateLimit(userId, apiPath);

        // Add rate limit header
        response.setHeader("X-RateLimit-Limit", String.valueOf(result.getLimit()));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(result.getRemainingRequests()));
        response.setHeader("X-RateLimit-Reset", String.valueOf(result.getResetTime()));

        if(!result.isAllowed()) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("/application/json");
            try {
                response.getWriter().write(String.format("Rate Limit exceeded : Limit : %d, Remaining %d, Reset Time : %d",
                        result.getLimit(), result.getRemainingRequests(), result.getResetTime()));
            } catch (Exception e) {
                // Log error
            }
            return false;
        }
        return true;
    }

}
