package com.bionova.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.DefaultCorsProcessor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityConfigCorsTest {

    private SecurityConfig createSecurityConfig(String allowedOrigins, String frontendUrl, String appBaseUrl) {
        SecurityConfig config = new SecurityConfig(null, null);
        ReflectionTestUtils.setField(config, "allowedOrigins", allowedOrigins);
        ReflectionTestUtils.setField(config, "frontendUrl", frontendUrl);
        ReflectionTestUtils.setField(config, "appBaseUrl", appBaseUrl);
        return config;
    }

    @Test
    void preflightAllowsSableSandboxPreviewAndLocalhost() throws Exception {
        SecurityConfig config = createSecurityConfig(
                "http://localhost:5173, http://localhost:3000, https://bionova-sandbox.vercel.app/",
                "",
                ""
        );
        CorsConfigurationSource source = config.corsConfigurationSource();
        DefaultCorsProcessor processor = new DefaultCorsProcessor();

        String[] allowedTestOrigins = {
                "https://bionova-sable.vercel.app",
                "https://bionova-sandbox.vercel.app",
                "https://bionova-git-main-team.vercel.app",
                "http://localhost:5173",
                "http://localhost:3000"
        };

        for (String origin : allowedTestOrigins) {
            MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/auth/login");
            request.addHeader("Origin", origin);
            request.addHeader("Access-Control-Request-Method", "POST");
            request.addHeader("Access-Control-Request-Headers", "Content-Type, Accept, Authorization");
            MockHttpServletResponse response = new MockHttpServletResponse();

            CorsConfiguration corsConfig = source.getCorsConfiguration(request);
            boolean accepted = processor.processRequest(corsConfig, request, response);

            assertTrue(accepted, "Expected preflight to be accepted for origin: " + origin);
            assertEquals(origin, response.getHeader("Access-Control-Allow-Origin"));
            assertEquals("true", response.getHeader("Access-Control-Allow-Credentials"));
        }
    }

    @Test
    void actualLoginPostAllowsSableOrigin() throws Exception {
        SecurityConfig config = createSecurityConfig(
                "http://localhost:5173, https://bionova-sandbox.vercel.app",
                "",
                ""
        );
        CorsConfigurationSource source = config.corsConfigurationSource();
        DefaultCorsProcessor processor = new DefaultCorsProcessor();

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
        request.addHeader("Origin", "https://bionova-sable.vercel.app");
        MockHttpServletResponse response = new MockHttpServletResponse();

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);
        boolean accepted = processor.processRequest(corsConfig, request, response);

        assertTrue(accepted, "Expected actual POST request to be accepted for https://bionova-sable.vercel.app");
        assertEquals("https://bionova-sable.vercel.app", response.getHeader("Access-Control-Allow-Origin"));
        assertEquals("true", response.getHeader("Access-Control-Allow-Credentials"));
    }

    @Test
    void preflightRejectsUnknownThirdPartyOrigin() throws Exception {
        SecurityConfig config = createSecurityConfig(
                "http://localhost:5173,https://bionova-sable.vercel.app",
                "",
                ""
        );
        CorsConfigurationSource source = config.corsConfigurationSource();
        DefaultCorsProcessor processor = new DefaultCorsProcessor();

        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/auth/login");
        request.addHeader("Origin", "https://evil.example.com");
        request.addHeader("Access-Control-Request-Method", "POST");
        MockHttpServletResponse response = new MockHttpServletResponse();

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);
        processor.processRequest(corsConfig, request, response);

        assertEquals(403, response.getStatus());
        assertNull(response.getHeader("Access-Control-Allow-Origin"));
    }
}
