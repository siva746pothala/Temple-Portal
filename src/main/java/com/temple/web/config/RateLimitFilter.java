package com.temple.web.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> FORM_PATHS = Set.of(
        "/offerings/book", "/rooms/book", "/donations/submit"
    );

    private static class WindowCounter {
        volatile long windowStartEpochSec;
        final AtomicInteger count = new AtomicInteger(0);
    }

    private final Map<String, WindowCounter> buckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            String path = request.getRequestURI();
            int limit = 0;
            if ("/admin/login".equals(path)) {
                limit = 5;
            } else if (FORM_PATHS.contains(path)) {
                limit = 15;
            }

            if (limit > 0) {
                String key = request.getRemoteAddr() + ":" + path;
                if (!allowRequest(key, limit)) {
                    response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                    response.setContentType("text/plain;charset=UTF-8");
                    response.getWriter().write("Too many requests. Please wait 1 minute before trying again.");
                    return;
                }
            }
        }
        chain.doFilter(request, response);
    }

    private static final int MAX_BUCKET_ENTRIES = 10_000;

    private boolean allowRequest(String key, int maxPerMinute) {
        long now = Instant.now().getEpochSecond();
        if (buckets.size() > MAX_BUCKET_ENTRIES) {
            buckets.entrySet().removeIf(entry -> now - entry.getValue().windowStartEpochSec >= 60);
        }
        WindowCounter counter = buckets.computeIfAbsent(key, k -> {
            WindowCounter wc = new WindowCounter();
            wc.windowStartEpochSec = now;
            return wc;
        });

        synchronized (counter) {
            if (now - counter.windowStartEpochSec >= 60) {
                counter.windowStartEpochSec = now;
                counter.count.set(1);
                return true;
            }
            return counter.count.incrementAndGet() <= maxPerMinute;
        }
    }
}
