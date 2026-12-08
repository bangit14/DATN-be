package com.backend.itjob.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.backend.itjob.auth.dto.request.ChangePasswordRequest;
import com.backend.itjob.auth.dto.request.GoogleAuthRequest;
import com.backend.itjob.auth.dto.request.LoginRequest;
import com.backend.itjob.auth.dto.request.LogoutRequest;
import com.backend.itjob.auth.dto.request.RegisterRequest;
import com.backend.itjob.auth.dto.response.AccountResponse;
import com.backend.itjob.auth.dto.response.AuthResponse;
import com.backend.itjob.auth.entity.RefreshToken;
import com.backend.itjob.auth.entity.UserAccount;
import com.backend.itjob.auth.enums.AccountStatus;
import com.backend.itjob.auth.enums.AccountType;
import com.backend.itjob.auth.enums.ErrorCode;
import com.backend.itjob.auth.enums.Role;
import com.backend.itjob.auth.exception.AppException;
import com.backend.itjob.auth.mapper.db.RefreshTokenMapper;
import com.backend.itjob.auth.mapper.db.UserAccountMapper;
import com.backend.itjob.auth.service.AuthService;
import com.backend.itjob.auth.service.TokenService;
import com.backend.itjob.profile.dto.request.AutoCreateProfileRequest;
import com.backend.itjob.profile.service.CandidateService;
import com.backend.itjob.profile.service.EmployerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl extends ServiceImpl<UserAccountMapper, UserAccount> implements AuthService {
    private final UserAccountMapper userAccountMapper;
    private final RefreshTokenMapper refreshTokenMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final RestTemplate restTemplate;
    private final CandidateService candidateService;
    private final EmployerService employerService;

    @Value("${app.oauth.google.enabled:false}")
    private boolean googleOauthEnabled;

    @Value("${app.oauth.google.client-id:}")
    private String googleClientId;

    @Value("${app.oauth.google.token-info-url:https://oauth2.googleapis.com/tokeninfo}")
    private String googleTokenInfoUrl;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthResponse register(RegisterRequest request) {
        Objects.requireNonNull(request, "Register request must not be null");
        if (request.getRole() != Role.CANDIDATE) {
            throw new AppException(ErrorCode.EMPLOYER_REGISTRATION_DISABLED);
        }
        String email = request.getEmail().trim().toLowerCase();

        boolean exists = userAccountMapper.exists(
                new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getEmail, email)
        );
        if (exists) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        UserAccount user = new UserAccount();
        BeanUtils.copyProperties(request, user);
        user.setId(UUID.randomUUID());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setAccountType(AccountType.DEFAULT);
        user.setStatus(AccountStatus.ACTIVE);
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());
        userAccountMapper.insert(user);

        try {
            AutoCreateProfileRequest profileRequest = AutoCreateProfileRequest.builder()
                    .userId(user.getId())
                    .fullName(request.getFullName())
                    .email(user.getEmail())
                    .phone(request.getPhone())
                    .build();
            candidateService.autoCreateProfile(profileRequest);
            log.info("Auto-created profile for userId={} with role={}", user.getId(), user.getRole());
        } catch (Exception e) {
            log.error("Failed to auto-create profile for userId={} (role={}): {}", user.getId(), user.getRole(), e.getMessage(), e);
            throw new AppException(ErrorCode.PROFILE_CREATION_FAILED, "Đăng ký thất bại: Không thể khởi tạo hồ sơ người dùng. Giao dịch đã được hủy bỏ.");
        }

        AuthResponse response = tokenService.issueTokens(user);
        response.setFullName(request.getFullName());

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthResponse login(LoginRequest request) {
        Objects.requireNonNull(request, "Login request must not be null");
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            UserAccount user = userAccountMapper.selectOne(
                    new LambdaQueryWrapper<UserAccount>()
                            .eq(UserAccount::getEmail, request.getEmail().trim().toLowerCase())
            );

            if (user == null) {
                throw new AppException(ErrorCode.USER_NOT_FOUND);
            }

            if (user.getStatus() != AccountStatus.ACTIVE) {
                throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
            }

            AuthResponse response = tokenService.issueTokens(user);
            String role = user.getRole().name();
            String fullName = getFullNameFromProfile(user.getId(), role);
            response.setFullName(fullName);

            return response;

        } catch (BadCredentialsException ex) {
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);

        } catch (DisabledException | LockedException ex) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthResponse googleAuth(GoogleAuthRequest request) {
        Objects.requireNonNull(request, "GoogleAuth request must not be null");
        if (request.getRole() != null && request.getRole() != Role.CANDIDATE) {
            throw new AppException(ErrorCode.EMPLOYER_REGISTRATION_DISABLED);
        }
        log.info("Processing Google authentication request with role: {}", request.getRole());

        // 1. Verify token with Google API and extract user info
        GoogleUserInfo googleUser = verifyGoogleIdToken(request.getIdToken());

        // 2. Lookup existing user or register a new one
        UserAccount existingUser = userAccountMapper.selectOne(
                new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getEmail, googleUser.email())
        );
        boolean isNewUser = (existingUser == null);

        UserAccount user = isNewUser
                ? registerNewGoogleUser(googleUser, request.getRole())
                : validateExistingGoogleUser(existingUser);

        // 3. Idempotently provision the profile on every candidate Google login.
        // This also repairs Google accounts created while candidate-service was unavailable.
        if (user.getRole() == Role.CANDIDATE) {
            try {
                syncProfileForGoogleUser(user, googleUser);
            } catch (AppException exception) {
                if (isNewUser) {
                    compensateGoogleUserCreation(user.getId());
                }
                throw exception;
            }
        }

        // 4. Issue tokens
        AuthResponse authResponse = tokenService.issueTokens(user);

        // 5. Resolve user's full name
        String resolvedFullName = isNewUser
                ? googleUser.name()
                : getFullNameFromProfile(user.getId(), user.getRole().name());
        authResponse.setFullName(resolvedFullName != null && !resolvedFullName.equals("User") ? resolvedFullName : googleUser.name());

        return authResponse;
    }

    /**
     * Verifies Google ID Token via Google's tokeninfo endpoint.
     */
    private GoogleUserInfo verifyGoogleIdToken(String idToken) {
        if (!googleOauthEnabled || googleClientId == null || googleClientId.isBlank()) {
            log.error("Google OAuth is disabled or GOOGLE_OAUTH_CLIENT_ID is not configured");
            throw new AppException(ErrorCode.INVALID_GOOGLE_TOKEN, "Google OAuth is not configured");
        }
        if (idToken == null || idToken.trim().isEmpty()) {
            throw new AppException(ErrorCode.INVALID_GOOGLE_TOKEN, "Google ID Token is required");
        }

        Map<String, Object> payload;
        try {
            String verifyUrl = googleTokenInfoUrl + "?id_token=" + URLEncoder.encode(idToken.trim(), StandardCharsets.UTF_8);
            ResponseEntity<Map> response = restTemplate.getForEntity(verifyUrl, Map.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new AppException(ErrorCode.INVALID_GOOGLE_TOKEN);
            }
            payload = response.getBody();
        } catch (AppException ae) {
            throw ae;
        } catch (Exception e) {
            log.error("Failed to verify Google ID token with Google API: {}", e.getMessage());
            throw new AppException(ErrorCode.INVALID_GOOGLE_TOKEN, "Xác thực tài khoản Google không thành công: " + e.getMessage());
        }

        String email = (String) payload.get("email");
        if (email == null || email.trim().isEmpty()) {
            throw new AppException(ErrorCode.INVALID_GOOGLE_TOKEN, "Không tìm thấy email từ tài khoản Google");
        }
        email = email.trim().toLowerCase();

        // Without this an unverified Google address could take over an existing local account.
        if (!"true".equalsIgnoreCase(String.valueOf(payload.get("email_verified")))) {
            throw new AppException(ErrorCode.INVALID_GOOGLE_TOKEN, "Google email is not verified");
        }

        String aud = (String) payload.get("aud");
        if (!googleClientId.equals(aud)) {
            log.warn("Google ID token audience mismatch. Expected: {}, Got: {}", googleClientId, aud);
            throw new AppException(ErrorCode.INVALID_GOOGLE_TOKEN, "Google ID token audience is invalid");
        }

        String name = (String) payload.get("name");
        if (name == null || name.trim().isEmpty()) {
            name = email.split("@")[0];
        }
        String picture = (String) payload.get("picture");

        return new GoogleUserInfo(email, name, picture);
    }

    private UserAccount validateExistingGoogleUser(UserAccount user) {
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }
        log.info("Google login successful for existing user: {}", user.getEmail());
        return user;
    }

    private UserAccount registerNewGoogleUser(GoogleUserInfo googleUser, Role requestedRole) {
        Role targetRole = (requestedRole != null) ? requestedRole : Role.CANDIDATE;

        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setEmail(googleUser.email());
        user.setPasswordHash(null);
        user.setRole(targetRole);
        user.setAccountType(AccountType.GOOGLE);
        user.setStatus(AccountStatus.ACTIVE);
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());

        userAccountMapper.insert(user);
        log.info("Auto-registered new user from Google: {} with role: {} and accountType: GOOGLE", googleUser.email(), targetRole);
        return user;
    }

    private void syncProfileForGoogleUser(UserAccount user, GoogleUserInfo googleUser) {
        try {
            AutoCreateProfileRequest profileRequest = AutoCreateProfileRequest.builder()
                    .userId(user.getId())
                    .fullName(googleUser.name())
                    .email(user.getEmail())
                    .build();
            candidateService.autoCreateProfile(profileRequest);
            log.info("Candidate profile is ready for Google userId={}", user.getId());
        } catch (Exception e) {
            log.error("Could not provision candidate profile for Google userId={}: {}", user.getId(), e.getMessage());
            throw new AppException(
                    ErrorCode.PROFILE_CREATION_FAILED,
                    "Không thể khởi tạo hồ sơ ứng viên. Vui lòng thử lại sau."
            );
        }
    }

    /**
     * Provides a safety net for a failed cross-service provisioning call.
     * The surrounding transaction also rolls this insert back; this explicit delete
     * protects deployments where transaction management is misconfigured.
     */
    private void compensateGoogleUserCreation(UUID userId) {
        try {
            userAccountMapper.deleteById(userId);
            log.info("Compensated failed Google registration by deleting userId={}", userId);
        } catch (Exception deleteException) {
            log.error("Could not compensate failed Google registration for userId={}", userId, deleteException);
        }
    }

    private record GoogleUserInfo(String email, String name, String picture) {}

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logout(LogoutRequest request) {
        Objects.requireNonNull(request, "Logout request must not be null");
        RefreshToken token = refreshTokenMapper.selectOne(
                new LambdaQueryWrapper<RefreshToken>()
                        .eq(RefreshToken::getToken, request.getRefreshToken())
        );
        if (token != null) {
            token.setRevoked(true);
            refreshTokenMapper.updateById(token);
        }
    }

    private String getFullNameFromProfile(UUID userId, String role) {
        try {
            String name = switch (role) {
                case "CANDIDATE", "STUDENT" -> candidateService.getFullNameByUserId(userId);
                case "EMPLOYER" -> employerService.getFullNameByUserId(userId);
                default -> null;
            };
            return name != null && !name.isBlank() ? name : "User";
        } catch (Exception e) {
            log.warn("Could not fetch profile for user {}: {}", userId, e.getMessage());
        }
        return "User";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(ChangePasswordRequest request) {
        Objects.requireNonNull(request, "ChangePassword request must not be null");
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        String currentPrincipal = authentication.getName();

        UserAccount user = userAccountMapper.selectOne(
                new LambdaQueryWrapper<UserAccount>()
                        .eq(UserAccount::getEmail, currentPrincipal.trim().toLowerCase())
        );

        if (user == null) {
            try {
                user = userAccountMapper.selectById(UUID.fromString(currentPrincipal));
            } catch (IllegalArgumentException ignored) {
            }
        }

        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }

        if (user.getPasswordHash() != null && !user.getPasswordHash().isBlank()) {
            if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
                throw new AppException(ErrorCode.INVALID_CREDENTIALS, "Mật khẩu cũ không chính xác");
            }
        }

        if (request.getConfirmPassword() != null && !request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new AppException(ErrorCode.INVALID_CREDENTIALS, "Mật khẩu xác nhận không khớp");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(Instant.now());
        userAccountMapper.updateById(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccount() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        String principal = authentication.getName();
        UserAccount user = null;
        try {
            user = userAccountMapper.selectById(UUID.fromString(principal));
        } catch (Exception e) {
            user = userAccountMapper.selectOne(
                    new LambdaQueryWrapper<UserAccount>()
                            .eq(UserAccount::getEmail, principal.trim().toLowerCase())
            );
        }

        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }

        java.util.Set<String> authorities = authentication.getAuthorities().stream()
                .map(org.springframework.security.core.GrantedAuthority::getAuthority)
                .collect(java.util.stream.Collectors.toSet());

        String roleStr = user.getRole().name();
        String fullName = getFullNameFromProfile(user.getId(), roleStr);

        AccountResponse response = new AccountResponse();
        BeanUtils.copyProperties(user, response);
        response.setLogin(user.getEmail());
        response.setEmail(user.getEmail());
        response.setFullName(fullName);
        response.setActivated(user.isActivated());
        response.setLangKey(user.getLangKey() != null ? user.getLangKey() : "vi");
        response.setAuthorities(authorities);

        return response;
    }
}
