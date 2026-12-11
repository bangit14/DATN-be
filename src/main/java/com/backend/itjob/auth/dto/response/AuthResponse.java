package com.backend.itjob.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private Long userId;
    private String role;
    private String fullName;
    private String email;

    @JsonProperty("id_token")
    private String idToken;

    private String accessToken;
    private String refreshToken;

    @Builder.Default
    private String tokenType = "Bearer";

    private long expiresInSeconds;
    private long issuedAt;
    private long expiresAt;
}
