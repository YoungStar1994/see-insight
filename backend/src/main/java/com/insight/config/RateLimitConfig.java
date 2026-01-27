package com.insight.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 速率限制配置
 * 基于令牌桶算法实现简单的请求速率限制
 */
@Configuration
@Slf4j
public class RateLimitConfig {

    // IP -> Bucket 映射，用于存储每个 IP 的令牌桶
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    // 15 分钟内最多 100 个请求
    private static final int REQUESTS_PER_WINDOW = 100;
    private static final Duration WINDOW_DURATION = Duration.ofMinutes(15);

    /**
     * 获取或创建指定 IP 的令牌桶
     */
    private Bucket getBucket(String ip) {
        return buckets.computeIfAbsent(ip, k -> {
            Bandwidth limit = Bandwidth.classic(REQUESTS_PER_WINDOW,
                    Refill.intervally(REQUESTS_PER_WINDOW, WINDOW_DURATION));
            return Bucket.builder().addLimit(limit).build();
        });
    }

    /**
     * 速率限制过滤器
     */
    @Bean
    public OncePerRequestFilter rateLimitFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain filterChain)
                    throws ServletException, IOException {

                // 只对 /insight 路径进行速率限制
                String path = request.getRequestURI();
                if (!path.startsWith("/insight")) {
                    filterChain.doFilter(request, response);
                    return;
                }

                String clientIp = getClientIp(request);
                Bucket bucket = getBucket(clientIp);

                if (bucket.tryConsume(1)) {
                    filterChain.doFilter(request, response);
                } else {
                    log.warn("Rate limit exceeded for IP: {}", clientIp);
                    response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(
                            "{\"code\":\"429\",\"message\":\"请求过于频繁，请稍后再试\",\"data\":null}");
                }
            }

            private String getClientIp(HttpServletRequest request) {
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("X-Real-IP");
                }
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getRemoteAddr();
                }
                // 如果有多个 IP，取第一个
                if (ip != null && ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip != null ? ip : "unknown";
            }
        };
    }
}
