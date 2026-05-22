package com.finance.api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {
    
    @Value("${security.rate-limit.max-requests}")
    private int maxRequests;
    
    @Value("${security.rate-limit.time-window}")
    private long timeWindowMs;
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        
        String clientIp = getClientIp(request);
        String key = "rate_limit:" + clientIp;
        
        Long requestCount = redisTemplate.opsForValue().increment(key);
        
        if (requestCount == 1) {
            redisTemplate.expire(key, timeWindowMs, TimeUnit.MILLISECONDS);
        }
        
        if (requestCount > maxRequests) {
            log.warn("Rate limit exceeded for IP: {}", clientIp);
            response.setStatus(429);
            response.setContentType("application/problem+json");
            response.getWriter().write(String.format(
                "{\"type\":\"about:blank\",\"title\":\"Too Many Requests\",\"status\":429,\"detail\":\"Rate limit exceeded. Try again later.\",\"instance\":\"%s\"}",
                request.getRequestURI()
            ));
            return;
        }
        
        response.setHeader("X-RateLimit-Limit", String.valueOf(maxRequests));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(maxRequests - requestCount));
        response.setHeader("X-RateLimit-Reset", String.valueOf(
            Instant.now().plusMillis(timeWindowMs).getEpochSecond()));
        
        filterChain.doFilter(request, response);
    }
    
    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty()) {
            return xfHeader.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isEmpty()) {
            return realIp;
        }
        return request.getRemoteAddr();
    }
}