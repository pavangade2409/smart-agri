package com.agri.agent.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtAuthenticationFilterTest {
    private static final String SECRET =
            "test-jwt-secret-must-be-at-least-32-characters";

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void acceptsValidFarmerTokenAndUsesTokenIdentity() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(SECRET);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/farmer-agent/ask");
        request.addHeader("Authorization", "Bearer " + token(42L, "FARMER"));
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean();
        FilterChain chain = (req, res) -> continued.set(true);

        filter.doFilter(request, response, chain);

        assertTrue(continued.get());
        assertEquals(42L, ((AgentPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal()).userId());
    }

    @Test
    void rejectsInvalidTokenBeforeContinuing() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(SECRET);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/farmer-agent/ask");
        request.addHeader("Authorization", "Bearer invalid");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean();

        filter.doFilter(request, response, (req, res) -> continued.set(true));

        assertEquals(401, response.getStatus());
        assertFalse(continued.get());
    }

    private String token(Long userId, String role) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        return Jwts.builder()
                .subject("farmer@example.test")
                .claim("userId", userId)
                .claim("role", role)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + 60_000))
                .signWith(key)
                .compact();
    }
}
