package com.bionova.config;

import com.bionova.security.JwtAuthFilter;
import com.bionova.security.RbacGuardFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Configuration
public class SecurityConfig {

    @Value("${app.cors.allowed-origins:http://localhost:5173,http://localhost:3000,https://bionova-sable.vercel.app,https://bionova-sandbox.vercel.app}")
    private String allowedOrigins;

    @Value("${FRONTEND_URL:}")
    private String frontendUrl;

    @Value("${app.base-url:}")
    private String appBaseUrl;

    private final JwtAuthFilter jwtAuthFilter;
    private final RbacGuardFilter rbacGuardFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, RbacGuardFilter rbacGuardFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.rbacGuardFilter = rbacGuardFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Allow CORS preflight requests
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // Public endpoints – no token needed
                .requestMatchers(
                    "/ws/**",
                    "/api/auth/**",
                    "/api/external-tasks/**",
                    "/api/storage/view",
                    "/api/storage/download",
                    "/api/inventory/sku/**",
                    // Swagger UI
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/api-docs",
                    "/api-docs/**",
                    "/v3/api-docs",
                    "/v3/api-docs/**"
                ).permitAll()
                // Everything else requires a valid JWT
                .anyRequest().authenticated()
            )

            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterAfter(rbacGuardFilter, JwtAuthFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(resolveAllowedOriginPatterns());
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Authorization", "Content-Disposition"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    private List<String> resolveAllowedOriginPatterns() {
        Set<String> origins = new LinkedHashSet<>();

        addOriginsFromCsv(origins, allowedOrigins);
        addOriginIfValid(origins, frontendUrl);
        addOriginIfValid(origins, appBaseUrl);

        // Always allow known BioNova web deployments (production, sandbox, Vercel previews) and local dev servers
        origins.add("https://bionova-sable.vercel.app");
        origins.add("https://bionova-sandbox.vercel.app");
        origins.add("https://bionova-*.vercel.app");
        origins.add("http://localhost:*");
        origins.add("http://127.0.0.1:*");

        return new ArrayList<>(origins);
    }

    private void addOriginsFromCsv(Set<String> origins, String csv) {
        if (csv == null || csv.isBlank()) {
            return;
        }
        for (String entry : csv.split(",")) {
            addOriginIfValid(origins, entry);
        }
    }

    private void addOriginIfValid(Set<String> origins, String rawOrigin) {
        if (rawOrigin == null) {
            return;
        }
        String trimmed = rawOrigin.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        if (trimmed.isEmpty()) {
            return;
        }
        if (trimmed.contains("*")) {
            origins.add(trimmed);
            return;
        }
        try {
            URI uri = URI.create(trimmed);
            if (uri.getScheme() != null && uri.getHost() != null) {
                int port = uri.getPort();
                String normalized = uri.getScheme().toLowerCase() + "://" + uri.getHost() + (port != -1 ? ":" + port : "");
                origins.add(normalized);
                return;
            }
        } catch (IllegalArgumentException ignored) {
            // Fall back to raw trimmed origin string below
        }
        origins.add(trimmed);
    }
}
