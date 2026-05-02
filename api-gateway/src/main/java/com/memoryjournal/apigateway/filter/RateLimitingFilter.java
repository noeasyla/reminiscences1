package com.memoryjournal.apigateway.filter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.nio.charset.StandardCharsets;

/**
 * Rate limiting filter for API Gateway.
 * Implements token bucket algorithm for rate limiting per user/IP.
 */
@Component
@Slf4j
public class RateLimitingFilter extends AbstractGatewayFilterFactory<RateLimitingFilter.Config> {

    // Store buckets per key (user ID or IP)
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    
    // Default rate limits
    private static final int DEFAULT_REQUESTS_PER_MINUTE = 60;
    private static final int DEFAULT_REQUESTS_PER_HOUR = 1000;
    
    @Value("${rate.limit.default.requests-per-minute:60}")
    private int defaultRequestsPerMinute;
    
    @Value("${rate.limit.default.requests-per-hour:1000}")
    private int defaultRequestsPerHour;
    
    @Value("${rate.limit.auth.requests-per-minute:30}")
    private int authRequestsPerMinute;
    
    @Value("${rate.limit.auth.requests-per-hour:500}")
    private int authRequestsPerHour;
    
    // Rate limit headers
    private static final String RATE_LIMIT_REMAINING = "X-Rate-Limit-Remaining";
    private static final String RATE_LIMIT_RESET = "X-Rate-Limit-Reset";
    private static final String RATE_LIMIT_LIMIT = "X-Rate-Limit-Limit";

    public RateLimitingFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String key = getRateLimitKey(exchange.getRequest());
            String path = exchange.getRequest().getPath().toString();
            
            // Determine rate limits based on route
            int requestsPerMinute = config.getRequestsPerMinute();
            int requestsPerHour = config.getRequestsPerHour();
            
            // Override for auth routes if not explicitly configured
            if (path.startsWith("/api/auth/") && config.getRequestsPerMinute() == DEFAULT_REQUESTS_PER_MINUTE) {
                requestsPerMinute = authRequestsPerMinute;
                requestsPerHour = authRequestsPerHour;
            }
            
            // Get or create bucket for this key with appropriate limits
            Bucket bucket = buckets.computeIfAbsent(key, k -> createBucket(requestsPerMinute, requestsPerHour));
            
            // Try to consume a token
            if (bucket.tryConsume(1)) {
                // Success - add rate limit headers
                long remainingTokens = bucket.getAvailableTokens();
                exchange.getResponse().getHeaders().add(RATE_LIMIT_REMAINING, String.valueOf(remainingTokens));
                exchange.getResponse().getHeaders().add(RATE_LIMIT_LIMIT, String.valueOf(requestsPerMinute));
                
                log.debug("Rate limit passed for key: {}, remaining tokens: {}", key, remainingTokens);
                return chain.filter(exchange);
            } else {
                // Rate limit exceeded
                log.warn("Rate limit exceeded for key: {}", key);
                return rateLimitExceededResponse(exchange.getResponse(), key, requestsPerMinute);
            }
        };
    }

    /**
     * Get rate limit key (user ID if available, otherwise IP address).
     */
    private String getRateLimitKey(org.springframework.http.server.reactive.ServerHttpRequest request) {
        // Try to get user ID from header (added by AuthenticationFilter)
        String userId = request.getHeaders().getFirst("X-User-Id");
        if (StringUtils.hasText(userId)) {
            return "user:" + userId;
        }
        
        // Fall back to IP address
        String ipAddress = getClientIp(request);
        return "ip:" + ipAddress;
    }

    /**
     * Get client IP address from request.
     */
    private String getClientIp(org.springframework.http.server.reactive.ServerHttpRequest request) {
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (StringUtils.hasText(xForwardedFor)) {
            // Get the first IP in the list (client IP)
            return xForwardedFor.split(",")[0].trim();
        }
        
        // Fall back to remote address
        if (request.getRemoteAddress() != null) {
            return request.getRemoteAddress().getAddress().getHostAddress();
        }
        
        return "unknown";
    }

    /**
     * Create a new token bucket with configured limits.
     */
    private Bucket createBucket(int requestsPerMinute, int requestsPerHour) {
        // Per-minute limit
        Bandwidth minuteLimit = Bandwidth.classic(
            requestsPerMinute,
            Refill.intervally(requestsPerMinute, Duration.ofMinutes(1))
        );
        
        // Per-hour limit
        Bandwidth hourLimit = Bandwidth.classic(
            requestsPerHour,
            Refill.intervally(requestsPerHour, Duration.ofHours(1))
        );
        
        return Bucket4j.builder()
            .addLimit(minuteLimit)
            .addLimit(hourLimit)
            .build();
    }

    /**
     * Return rate limit exceeded response.
     */
    private Mono<Void> rateLimitExceededResponse(ServerHttpResponse response, String key, int limit) {
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.getHeaders().add(RATE_LIMIT_REMAINING, "0");
        response.getHeaders().add(RATE_LIMIT_LIMIT, String.valueOf(limit));
        response.getHeaders().add(RATE_LIMIT_RESET, String.valueOf(System.currentTimeMillis() + 60000)); // Reset in 1 minute
        
        String responseBody = String.format(
            "{\"timestamp\": \"%s\", \"status\": 429, \"error\": \"Too Many Requests\", " +
            "\"message\": \"Rate limit exceeded. Please try again later.\", " +
            "\"key\": \"%s\", \"limit\": %d}",
            new Date().toInstant().toString(),
            key,
            limit
        );
        
        DataBuffer buffer = response.bufferFactory().wrap(responseBody.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    public static class Config {
        // Configuration properties
        private int requestsPerMinute = DEFAULT_REQUESTS_PER_MINUTE;
        private int requestsPerHour = DEFAULT_REQUESTS_PER_HOUR;
        
        public int getRequestsPerMinute() {
            return requestsPerMinute;
        }
        
        public void setRequestsPerMinute(int requestsPerMinute) {
            this.requestsPerMinute = requestsPerMinute;
        }
        
        public int getRequestsPerHour() {
            return requestsPerHour;
        }
        
        public void setRequestsPerHour(int requestsPerHour) {
            this.requestsPerHour = requestsPerHour;
        }
    }
}