package com.backend.itjob.profile.dto.response.candidate;

import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisibilityResponse {
    private Long id;
    private Long userId;
    private boolean publicProfile;
}
