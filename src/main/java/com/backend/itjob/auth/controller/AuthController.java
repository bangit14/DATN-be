package com.backend.itjob.auth.controller;

import com.backend.itjob.auth.dto.request.*;
import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.auth.dto.response.AuthResponse;
import com.backend.itjob.auth.enums.SuccessCode;
import com.backend.itjob.auth.service.AuthService;
import com.backend.itjob.auth.service.TokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;

    // Refresh token lives in an HttpOnly cookie so page scripts (XSS) can never read it.
    static final String REFRESH_COOKIE = "refresh_token";
    private static final long REFRESH_COOKIE_SECONDS = 7L * 24 * 3600;

    @Value("${app.cookie.secure}")
    private boolean cookieSecure;

    private ResponseCookie refreshCookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSecure ? "None" : "Strict")
                .path("/api/auth")
                .maxAge(maxAgeSeconds)
                .build();
    }

    /** Moves the refresh token from the JSON body into the cookie. */
    private AuthResponse withRefreshCookie(AuthResponse result, HttpServletResponse response) {
        if (result.getRefreshToken() != null) {
            response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie(result.getRefreshToken(), REFRESH_COOKIE_SECONDS).toString());
            result.setRefreshToken(null);
        }
        return result;
    }

    private static String cookieValue(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (Cookie c : request.getCookies()) {
            if (REFRESH_COOKIE.equals(c.getName())) return c.getValue();
        }
        return null;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@RequestBody @Valid RegisterRequest request, HttpServletResponse response){
        AuthResponse result = withRefreshCookie(authService.register(request), response);
        return ResponseEntity
                .status(SuccessCode.REGISTER_SUCCESS.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.REGISTER_SUCCESS.getCode(),
                        SuccessCode.REGISTER_SUCCESS.getMessage(),
                        result
                ));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody @Valid LoginRequest request, HttpServletResponse response) {
        AuthResponse result = withRefreshCookie(authService.login(request), response);
        return ResponseEntity
                .status(SuccessCode.LOGIN_SUCCESS.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.LOGIN_SUCCESS.getCode(),
                        SuccessCode.LOGIN_SUCCESS.getMessage(),
                        result
                ));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@RequestBody @Valid ChangePasswordRequest request) {
        authService.changePassword(request);
        return ResponseEntity
                .status(SuccessCode.CHANGE_PASSWORD_SUCCESS.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.CHANGE_PASSWORD_SUCCESS.getCode(),
                        SuccessCode.CHANGE_PASSWORD_SUCCESS.getMessage(),
                        null
                ));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestBody(required = false) LogoutRequest request,
                                                    HttpServletRequest httpRequest, HttpServletResponse response) {
        LogoutRequest effective = request != null ? request : new LogoutRequest();
        String cookie = cookieValue(httpRequest);
        if (cookie != null) {
            effective.setRefreshToken(cookie);
        }
        authService.logout(effective);
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie("", 0).toString());
        return ResponseEntity
                .status(SuccessCode.LOGOUT_SUCCESS.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.LOGOUT_SUCCESS.getCode(),
                        SuccessCode.LOGOUT_SUCCESS.getMessage(),
                        null
                ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@RequestBody(required = false) RefreshTokenRequest request,
                                                             HttpServletRequest httpRequest, HttpServletResponse response){
        String token = cookieValue(httpRequest);
        if (token == null && request != null) {
            token = request.getRefreshToken();
        }
        AuthResponse result = withRefreshCookie(tokenService.refreshTokens(token), response);

        return ResponseEntity
                .status(SuccessCode.REFRESH_TOKEN_SUCCESS.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.REFRESH_TOKEN_SUCCESS.getCode(),
                        "Refresh token successfully",
                        result
                ));
    }

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<AuthResponse>> googleAuth(@RequestBody @Valid GoogleAuthRequest request, HttpServletResponse response) {
        AuthResponse result = withRefreshCookie(authService.googleAuth(request), response);
        return ResponseEntity
                .status(SuccessCode.GOOGLE_AUTH_SUCCESS.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.GOOGLE_AUTH_SUCCESS.getCode(),
                        SuccessCode.GOOGLE_AUTH_SUCCESS.getMessage(),
                        result
                ));
    }

    @GetMapping({"/me", "/account"})
    public ResponseEntity<ApiResponse<com.backend.itjob.auth.dto.response.AccountResponse>> getAccount() {
        com.backend.itjob.auth.dto.response.AccountResponse result = authService.getAccount();
        return ResponseEntity.ok(ApiResponse.success("SUCCESS", "Get account information successfully", result));
    }
}
