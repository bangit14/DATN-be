package com.backend.itjob.profile.dto.response.candidate.social;

import com.backend.itjob.profile.enums.SocialType;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialLinkResponse {
    private Long id;
    private SocialType type;
    private String url;
}
