package com.backend.itjob.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AntPathMatcher matcher = new AntPathMatcher();

    private static final List<String> WHITELIST = List.of(
            // Auth public
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/google",
            "/api/auth/refresh",
            "/api/auth/logout",
            "/api/auth/verify-email",
            "/api/auth/forgot-password",
            "/api/auth/reset-password",

            // Job public
            "/GET:/api/jobs/detail", "/GET:/api/jobs/search", "/GET:/api/jobs/industries", "/GET:/api/jobs/filter-options",
            "/POST:/api/jobs/getJobPostPage", "/POST:/api/jobs/filter", "/POST:/api/jobs/search",
            "/GET:/api/job-posts/detail", "/GET:/api/job-posts/search", "/GET:/api/job-posts/industries", "/GET:/api/job-posts/filter-options",
            "/POST:/api/job-posts/getJobPostPage", "/POST:/api/job-posts/filter", "/POST:/api/job-posts/search",
            "/GET:/api/internship-post/detail", "/GET:/api/internship-post/search", "/GET:/api/internship-post/industries", "/GET:/api/internship-post/filter-options",
            "/POST:/api/internship-post/getJobPostPage", "/POST:/api/internship-post/filter", "/POST:/api/internship-post/search",

            // Company & public profile
            "/GET:/api/profile/companies",
            "/GET:/api/profile/companies/",
            "/GET:/api/profile/companies/{companyId:\\d+}",
            "/GET:/api/profile/candidates/{userId:\\d+}",

            // Skill public
            "/GET:/api/skill/v1/categories",
            "/GET:/api/skill/v1/categories/**",
            "/GET:/api/skill/v1/skills",
            "/GET:/api/skill/v1/skills/**",
            "/GET:/api/skill/v1/skills/search",
            "/GET:/api/skill/v1/skills/search/**",
            "/GET:/api/skill/v1/skills/category/**",

            // Swagger & System
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/actuator/health",
            "/actuator/info",
            "/error",
            "/favicon.ico"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String path = request.getRequestURI();
        String method = request.getMethod();
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        boolean hasBearer = authHeader != null && authHeader.startsWith("Bearer ");

        if (isWhitelisted(path, method)) {
            if (hasBearer) {
                // Public endpoints must remain accessible even if the client sends a stale/expired token
                tryAuthenticateQuietly(authHeader.substring(7), request);
            }
            chain.doFilter(request, response);
            return;
        }

        if (!hasBearer) {
            unauthorized(response, "Missing or invalid Authorization header");
            return;
        }

        if (!authenticateFromToken(authHeader.substring(7), request, response)) {
            return;
        }
        chain.doFilter(request, response);
    }

    private void tryAuthenticateQuietly(String token, HttpServletRequest request) {
        if (!jwtService.isTokenValid(token)) {
            SecurityContextHolder.clearContext();
            return;
        }
        try {
            Long userId = jwtService.extractUserId(token);
            String role = jwtService.extractRole(token);

            List<GrantedAuthority> authorities = new ArrayList<>();
            if (role != null && !role.isBlank()) {
                String clean = role.trim();
                String baseRole = clean.startsWith("ROLE_") ? clean.substring(5) : clean;
                authorities.add(new SimpleGrantedAuthority("ROLE_" + baseRole));
                authorities.add(new SimpleGrantedAuthority(baseRole));
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userId.toString(), null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception e) {
            SecurityContextHolder.clearContext();
        }
    }

    private boolean authenticateFromToken(String token, HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!jwtService.isTokenValid(token)) {
            unauthorized(response, "Invalid or expired JWT token");
            return false;
        }

        try {
            Long userId = jwtService.extractUserId(token);
            String role = jwtService.extractRole(token);

            List<GrantedAuthority> authorities = new ArrayList<>();
            if (role != null && !role.isBlank()) {
                String clean = role.trim();
                String baseRole = clean.startsWith("ROLE_") ? clean.substring(5) : clean;
                authorities.add(new SimpleGrantedAuthority("ROLE_" + baseRole));
                authorities.add(new SimpleGrantedAuthority(baseRole));
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userId.toString(), null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            return true;
        } catch (Exception e) {
            log.error("JWT parse error: {}", e.getMessage());
            unauthorized(response, "Token parse error");
            return false;
        }
    }

    private boolean isWhitelisted(String path, String method) {
        return WHITELIST.stream().anyMatch(pattern -> {
            int i = pattern.indexOf(":/");
            if (i > 0) {
                return method.equals(pattern.substring(1, i)) && matcher.match(pattern.substring(i + 1), path);
            }
            return matcher.match(pattern, path);
        });
    }

    private void unauthorized(HttpServletResponse response, String message) throws IOException {
        log.warn("Unauthorized request: {}", message);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }
}
