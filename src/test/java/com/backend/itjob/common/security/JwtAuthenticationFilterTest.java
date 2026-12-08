package com.backend.itjob.common.security;

import com.backend.itjob.auth.entity.UserAccount;
import com.backend.itjob.auth.enums.Role;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtAuthenticationFilterTest {

    private static final String SECRET = "dGhpc2lzYXNlY3JldGtleWZvcmF1dGhjb21wb25lbnRzZWNyZXRrZXkxMjM0NTY=";
    private final JwtService jwtService = new JwtService(SECRET, 60);
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService);

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void jwtServiceGeneratesAndParsesToken() {
        UUID userId = UUID.randomUUID();
        UserAccount user = new UserAccount();
        user.setId(userId);
        user.setEmail("student@ptit.edu.vn");
        user.setRole(Role.CANDIDATE);

        String token = jwtService.generateToken(user);
        assertTrue(jwtService.isTokenValid(token));
        assertEquals(userId, jwtService.extractUserId(token));
        assertEquals("student@ptit.edu.vn", jwtService.extractEmail(token));
        assertEquals("CANDIDATE", jwtService.extractRole(token));
    }

    @Test
    void protectedEndpointWithoutTokenReturns401() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/profile/candidates/me");
        MockHttpServletResponse res = new MockHttpServletResponse();
        final boolean[] called = {false};
        FilterChain chain = (r, s) -> called[0] = true;

        filter.doFilter(req, res, chain);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, res.getStatus());
        assertFalse(called[0]);
    }

    @Test
    void protectedEndpointWithValidTokenSetsPrincipalAndBothRoleAuthorities() throws Exception {
        UUID userId = UUID.randomUUID();
        UserAccount user = new UserAccount();
        user.setId(userId);
        user.setEmail("hr@company.com");
        user.setRole(Role.EMPLOYER);
        String token = jwtService.generateToken(user);

        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/jobs/employer/my-posts");
        req.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        MockHttpServletResponse res = new MockHttpServletResponse();
        final boolean[] called = {false};
        FilterChain chain = (r, s) -> called[0] = true;

        filter.doFilter(req, res, chain);

        assertTrue(called[0]);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals(userId.toString(), auth.getPrincipal());
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_EMPLOYER")));
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("EMPLOYER")));
    }

    @Test
    void publicJobSearchAllowedWithoutToken() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/jobs/getJobPostPage");
        MockHttpServletResponse res = new MockHttpServletResponse();
        final boolean[] called = {false};
        FilterChain chain = (r, s) -> called[0] = true;

        filter.doFilter(req, res, chain);

        assertTrue(called[0]);
        assertEquals(HttpServletResponse.SC_OK, res.getStatus());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void publicEndpointWithInvalidTokenReturns401() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/jobs/detail");
        req.addHeader(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token");
        MockHttpServletResponse res = new MockHttpServletResponse();
        final boolean[] called = {false};
        FilterChain chain = (r, s) -> called[0] = true;

        filter.doFilter(req, res, chain);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, res.getStatus());
        assertFalse(called[0]);
    }
}
