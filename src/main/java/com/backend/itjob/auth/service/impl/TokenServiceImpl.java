package com.backend.itjob.auth.service.impl;

import com.backend.itjob.auth.dto.response.AuthResponse;
import com.backend.itjob.auth.entity.UserAccount;
import com.backend.itjob.auth.enums.AccountStatus;
import com.backend.itjob.auth.enums.ErrorCode;
import com.backend.itjob.auth.exception.AppException;
import com.backend.itjob.auth.mapper.db.UserAccountMapper;
import com.backend.itjob.auth.service.TokenService;
import com.backend.itjob.common.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private static final String RT_KEY_PREFIX = "auth:rt:";
    private static final String USER_RT_SET_PREFIX = "auth:user-rt:";
    private static final String VERIFY_KEY_PREFIX = "auth:verify:";

    private final JwtService jwtService;
    private final UserAccountMapper userAccountMapper;
    private final StringRedisTemplate redisTemplate;

    @Value("${app.jwt.refresh-expiration-days:7}")
    private long refreshExpirationDays = 7;

    @Value("${app.jwt.expiration-minutes:60}")
    private long accessExpirationMinutes = 60;

    @Override
    public AuthResponse issueTokens(UserAccount userAccount) {
        long accessTokenSeconds = accessExpirationMinutes * 60;
        long nowEpochMillis = Instant.now().toEpochMilli();
        long expiresAtEpochMillis = nowEpochMillis + accessTokenSeconds * 1000;

        String accessToken = jwtService.generateToken(userAccount);
        String refreshToken = UUID.randomUUID().toString();
        String tokenHash = sha256(refreshToken);
        Duration ttl = Duration.ofDays(refreshExpirationDays);

        String userIdStr = userAccount.getId().toString();
        redisTemplate.opsForValue().set(RT_KEY_PREFIX + tokenHash, userIdStr, ttl);
        redisTemplate.opsForSet().add(USER_RT_SET_PREFIX + userIdStr, tokenHash);
        redisTemplate.expire(USER_RT_SET_PREFIX + userIdStr, ttl);

        AuthResponse response = new AuthResponse();
        BeanUtils.copyProperties(userAccount, response);
        response.setUserId(userAccount.getId());
        response.setRole(userAccount.getRole() != null ? userAccount.getRole().name() : null);
        response.setEmail(userAccount.getEmail());
        response.setAccessToken(accessToken);
        response.setIdToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setTokenType("Bearer");
        response.setExpiresInSeconds(accessTokenSeconds);
        response.setIssuedAt(nowEpochMillis);
        response.setExpiresAt(expiresAtEpochMillis);

        return response;
    }

    @Override
    public AuthResponse refreshTokens(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new AppException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        String tokenHash = sha256(refreshToken);
        String rtKey = RT_KEY_PREFIX + tokenHash;
        String userIdStr = redisTemplate.opsForValue().getAndDelete(rtKey);
        if (userIdStr == null || userIdStr.isBlank()) {
            throw new AppException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        redisTemplate.opsForSet().remove(USER_RT_SET_PREFIX + userIdStr, tokenHash);

        Long userId = Long.valueOf(userIdStr);
        UserAccount user = userAccountMapper.selectById(userId);
        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }

        return issueTokens(user);
    }

    @Override
    public void revokeRefreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        String tokenHash = sha256(refreshToken);
        String userIdStr = redisTemplate.opsForValue().getAndDelete(RT_KEY_PREFIX + tokenHash);
        if (userIdStr != null && !userIdStr.isBlank()) {
            redisTemplate.opsForSet().remove(USER_RT_SET_PREFIX + userIdStr, tokenHash);
        }
    }

    @Override
    public void revokeAllRefreshTokens(Long userId) {
        if (userId == null) {
            return;
        }
        String setKey = USER_RT_SET_PREFIX + userId;
        Set<String> hashes = redisTemplate.opsForSet().members(setKey);
        if (hashes != null && !hashes.isEmpty()) {
            redisTemplate.delete(hashes.stream().map(h -> RT_KEY_PREFIX + h).toList());
        }
        redisTemplate.delete(setKey);
    }

    @Override
    public int countActiveRefreshTokens(Long userId) {
        if (userId == null) {
            return 0;
        }
        String setKey = USER_RT_SET_PREFIX + userId;
        Set<String> hashes = redisTemplate.opsForSet().members(setKey);
        if (hashes == null || hashes.isEmpty()) {
            return 0;
        }
        int active = 0;
        for (String hash : hashes) {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(RT_KEY_PREFIX + hash))) {
                active++;
            } else {
                redisTemplate.opsForSet().remove(setKey, hash);
            }
        }
        return active;
    }

    @Override
    public String issueVerificationToken(Long userId, String purpose, Duration ttl) {
        String rawToken = UUID.randomUUID().toString();
        String key = VERIFY_KEY_PREFIX + purpose + ":" + sha256(rawToken);
        redisTemplate.opsForValue().set(key, userId.toString(), ttl);
        return rawToken;
    }

    @Override
    public Long consumeVerificationToken(String token, String purpose) {
        if (token == null || token.isBlank()) {
            return null;
        }
        String key = VERIFY_KEY_PREFIX + purpose + ":" + sha256(token);
        String userIdStr = redisTemplate.opsForValue().getAndDelete(key);
        return (userIdStr != null && !userIdStr.isBlank()) ? Long.valueOf(userIdStr) : null;
    }

    private static String sha256(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
