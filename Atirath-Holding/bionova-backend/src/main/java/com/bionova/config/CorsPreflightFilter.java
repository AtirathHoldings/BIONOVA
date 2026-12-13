package com.bionova.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Handles browser preflight requests before the Spring Security filter chain. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorsPreflightFilter extends OncePerRequestFilter {

    private static final Set<String> ALLOWED_ORIGINS = Set.of(
        "https://bionova-sable.vercel.app",
        "https://bionova-sandbox.vercel.app"
    );
    private static final Pattern BIONOVA_VERCEL_PREVIEW =
        Pattern.compile("https://bionova-[a-z0-9-]+\\.vercel\\.app", Pattern.CASE_INSENSITIVE);
    private static final Set<String> ALLOWED_METHODS =
        Set.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD");
    private static final Set<String> ALLOWED_HEADERS =
        Set.of("authorization", "content-type", "accept", "x-requested-with");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"OPTIONS".equalsIgnoreCase(request.getMethod())
            || request.getHeader("Access-Control-Request-Method") == null;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        String origin = request.getHeader("Origin");
        String requestedMethod = request.getHeader("Access-Control-Request-Method");
        if (!isAllowedOrigin(origin) || requestedMethod == null
                || !ALLOWED_METHODS.contains(requestedMethod.toUpperCase(Locale.ROOT))
                || !hasOnlyAllowedHeaders(request.getHeader("Access-Control-Request-Headers"))) {
            filterChain.doFilter(request, response);
            return;
        }

        response.setHeader("Access-Control-Allow-Origin", origin);
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", String.join(", ", ALLOWED_METHODS));
        response.setHeader("Access-Control-Allow-Headers", String.join(", ", ALLOWED_HEADERS));
        response.setHeader("Access-Control-Max-Age", "3600");
        response.addHeader("Vary", "Origin");
        response.addHeader("Vary", "Access-Control-Request-Method");
        response.addHeader("Vary", "Access-Control-Request-Headers");
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private boolean isAllowedOrigin(String origin) {
        return origin != null && (ALLOWED_ORIGINS.contains(origin)
            || BIONOVA_VERCEL_PREVIEW.matcher(origin).matches());
    }

    private boolean hasOnlyAllowedHeaders(String requestedHeaders) {
        if (requestedHeaders == null || requestedHeaders.isBlank()) {
            return true;
        }
        return Arrays.stream(requestedHeaders.split(","))
            .map(header -> header.trim().toLowerCase(Locale.ROOT))
            .filter(header -> !header.isEmpty())
            .collect(Collectors.toSet())
            .stream()
            .allMatch(ALLOWED_HEADERS::contains);
    }
}
