package com.backend.itjob.common.security;

import com.backend.itjob.auth.entity.UserAccount;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtService {

    private final SecretKey key;
    private final long jwtExpirationMinutes;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-minutes:15}") long jwtExpirationMinutes) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.jwtExpirationMinutes = jwtExpirationMinutes;
    }

    public String generateToken(UserAccount userAccount) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(jwtExpirationMinutes * 60);

        return Jwts.builder()
                .subject(userAccount.getId().toString())
                .claim("email", userAccount.getEmail())
                .claim("role", userAccount.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
    }

    public Jws<Claims> parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = parse(token).getPayload();
            Date exp = claims.getExpiration();
            return exp == null || exp.after(new Date());
        } catch (ExpiredJwtException ex) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public UUID extractUserId(String token) {
        String subject = parse(token).getPayload().getSubject();
        try {
            return UUID.fromString(subject);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid userId format in JWT", e);
        }
    }

    public String extractEmail(String token) {
        return parse(token).getPayload().get("email", String.class);
    }

    public String extractRole(String token) {
        return parse(token).getPayload().get("role", String.class);
    }
}
