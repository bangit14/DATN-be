package com.backend.itjob.profile.dto.request.candidate.social;

import com.backend.itjob.profile.enums.SocialType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialLinkUpdateRequest {
    private SocialType type;
    private String url;
}
