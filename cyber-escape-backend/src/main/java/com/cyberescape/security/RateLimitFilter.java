package com.cyberescape.security;

import com.cyberescape.config.AppProperties;
import com.cyberescape.dto.ApiError;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Limitation de débit par IP (fenêtre fixe, en mémoire). Les soumissions de réponses sont plus restreintes. */
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private static final class Window {
        private final long start;
        private int count;

        private Window(long start) {
            this.start = start;
        }
    }

    private final AppProperties props;
    private final ObjectMapper objectMapper;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !props.rateLimit().enabled()
                || !request.getRequestURI().startsWith("/api/")
                || "OPTIONS".equals(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        boolean submit = "POST".equals(request.getMethod()) && request.getRequestURI().endsWith("/submit");
        int limit = submit ? props.rateLimit().maxSubmissions() : props.rateLimit().maxRequests();
        long windowMs = props.rateLimit().windowSeconds() * 1000L;
        long now = System.currentTimeMillis();
        String key = (submit ? "S:" : "G:") + request.getRemoteAddr();

        Window w = windows.compute(key, (k, old) -> {
            Window current = (old == null || now - old.start >= windowMs) ? new Window(now) : old;
            current.count++;
            return current;
        });

        if (windows.size() > 10_000) {
            windows.entrySet().removeIf(e -> now - e.getValue().start >= windowMs);
        }

        if (w.count > limit) {
            long retryAfter = Math.max(1, (windowMs - (now - w.start)) / 1000);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(retryAfter));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            objectMapper.writeValue(response.getWriter(),
                    ApiError.of(HttpStatus.TOO_MANY_REQUESTS, "Trop de requêtes, réessayez plus tard.",
                            request.getRequestURI()));
            return;
        }
        chain.doFilter(request, response);
    }
}
