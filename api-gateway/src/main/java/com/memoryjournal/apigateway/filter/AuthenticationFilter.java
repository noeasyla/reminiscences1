package com.memoryjournal.apigateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * Authentication filter for JWT token validation in API Gateway.
 * Validates JWT tokens for protected routes and extracts user ID for downstream services.
 */
@Component
@Slf4j
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    @Value("${jwt.secret}")
    private String jwtSecret;

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String USER_ID_HEADER = "X-User-Id";
    
    // Public routes that don't require authentication
    private static final List<String> PUBLIC_ROUTES = List.of(
        "/api/auth/register",
        "/api/auth/login",
        "/api/auth/refresh",
        "/api/auth/validate",
        "/swagger-ui.html",
        "/v3/api-docs",
        "/v3/api-docs/swagger-config",
        "/v3/api-docs/api-gateway",
        "/webjars",
        "/swagger-resources"
    );

    public AuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getPath().toString();
            
            // Check if route is public
            if (isPublicRoute(path)) {
                log.debug("Public route accessed: {}", path);
                return chain.filter(exchange);
            }
            
            // Get Authorization header
            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            
            if (!StringUtils.hasText(authHeader) || !authHeader.startsWith(BEARER_PREFIX)) {
                log.warn("Missing or invalid Authorization header for path: {}", path);
                return unauthorizedResponse(exchange.getResponse(), "Missing or invalid Authorization header");
            }
            
            // Extract token
            String token = authHeader.substring(BEARER_PREFIX.length());
            
            try {
                // Validate token
                if (!validateToken(token)) {
                    log.warn("Invalid JWT token for path: {}", path);
                    return unauthorizedResponse(exchange.getResponse(), "Invalid JWT token");
                }
                
                // Extract user ID from token
                String userId = extractUserIdFromToken(token);
                if (userId == null) {
                    log.warn("Could not extract user ID from token for path: {}", path);
                    return unauthorizedResponse(exchange.getResponse(), "Invalid token claims");
                }
                
                // Add user ID to request headers for downstream services
                ServerHttpRequest modifiedRequest = request.mutate()
                    .header(USER_ID_HEADER, userId)
                    .build();
                
                log.debug("Authenticated request for user: {}, path: {}", userId, path);
                return chain.filter(exchange.mutate().request(modifiedRequest).build());
                
            } catch (ExpiredJwtException ex) {
                log.warn("Expired JWT token for path: {}", path);
                return unauthorizedResponse(exchange.getResponse(), "Token has expired");
            } catch (SignatureException ex) {
                log.warn("Invalid JWT signature for path: {}", path);
                return unauthorizedResponse(exchange.getResponse(), "Invalid token signature");
            } catch (MalformedJwtException ex) {
                log.warn("Malformed JWT token for path: {}", path);
                return unauthorizedResponse(exchange.getResponse(), "Malformed token");
            } catch (UnsupportedJwtException ex) {
                log.warn("Unsupported JWT token for path: {}", path);
                return unauthorizedResponse(exchange.getResponse(), "Unsupported token format");
            } catch (IllegalArgumentException ex) {
                log.warn("JWT claims string is empty for path: {}", path);
                return unauthorizedResponse(exchange.getResponse(), "Invalid token claims");
            } catch (Exception ex) {
                log.error("Unexpected error during authentication for path: {}", path, ex);
                return unauthorizedResponse(exchange.getResponse(), "Authentication error");
            }
        };
    }

    /**
     * Check if the route is public (doesn't require authentication).
     */
    private boolean isPublicRoute(String path) {
        return PUBLIC_ROUTES.stream().anyMatch(path::startsWith);
    }

    /**
     * Validate JWT token.
     */
    private boolean validateToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
            
            // Check expiration
            Date expiration = claims.getExpiration();
            if (expiration.before(new Date())) {
                return false;
            }
            
            return true;
        } catch (Exception ex) {
            log.error("Token validation failed: {}", ex.getMessage());
            return false;
        }
    }

    /**
     * Extract user ID (subject) from JWT token.
     */
    private String extractUserIdFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
            
            return claims.getSubject();
        } catch (Exception ex) {
            log.error("Failed to extract user ID from token: {}", ex.getMessage());
            return null;
        }
    }

    /**
     * Return unauthorized response.
     */
    private Mono<Void> unauthorizedResponse(ServerHttpResponse response, String message) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        String responseBody = String.format(
            "{\"timestamp\": \"%s\", \"status\": 401, \"error\": \"Unauthorized\", \"message\": \"%s\"}",
            new Date().toInstant().toString(),
            message
        );
        
        DataBuffer buffer = response.bufferFactory().wrap(responseBody.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    public static class Config {
        // Configuration properties can be added here if needed
    }
}