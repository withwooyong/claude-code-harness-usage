package com.example.harness.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

// IP 기반 요청 제한 필터 — /api/chat, /api/harness, /api/tools 경로에 적용
// 주의: getRemoteAddr()는 직접 노출 환경을 가정함. 리버스 프록시 뒤에서는
// ForwardedHeaderFilter를 이 필터보다 먼저 등록해야 올바른 클라이언트 IP를 식별할 수 있음
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
            .maximumSize(100_000)
            .expireAfterAccess(2, TimeUnit.MINUTES)
            .build();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String clientIp = request.getRemoteAddr();
        Bucket bucket = buckets.get(clientIp, this::createBucket);

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(
                    "{\"message\":\"요청 횟수를 초과했습니다. 잠시 후 다시 시도해주세요.\"}"
            );
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // CORS preflight(OPTIONS)는 토큰을 소비하지 않음
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        // /api/chat, /api/harness, /api/tools 경로만 필터링
        String path = request.getRequestURI();
        boolean isChatPath = path.equals("/api/chat") || path.startsWith("/api/chat/");
        boolean isHarnessPath = path.equals("/api/harness") || path.startsWith("/api/harness/");
        boolean isToolsPath = path.equals("/api/tools") || path.startsWith("/api/tools/");
        return !isChatPath && !isHarnessPath && !isToolsPath;
    }

    // IP당 분당 10회 제한
    private Bucket createBucket(String key) {
        return Bucket.builder()
                .addLimit(limit -> limit.capacity(10).refillGreedy(10, Duration.ofMinutes(1)))
                .build();
    }
}
