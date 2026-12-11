package com.backend.itjob.auth.service;

import com.backend.itjob.auth.dto.response.AuthResponse;
import com.backend.itjob.auth.entity.UserAccount;

import java.time.Duration;

public interface TokenService {

    AuthResponse issueTokens(UserAccount userAccount);

    AuthResponse refreshTokens(String refreshToken);

    void revokeRefreshToken(String refreshToken);

    void revokeAllRefreshTokens(Long userId);

    int countActiveRefreshTokens(Long userId);

    String issueVerificationToken(Long userId, String purpose, Duration ttl);

    Long consumeVerificationToken(String token, String purpose);
}
