package com.backend.itjob.profile.dto.request;

import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AutoCreateProfileRequest {
    private Long userId;
    private String fullName;
    private String email;
    private String avatarUrl;
    private String phone;
    private String position;

    private Long companyId; // join this company instead of creating one
    private String companyName;
    private String companyTaxCode;
    private String companyIndustry;
    private String companyDescription;
    private String companyLogoUrl;
    private String companyWebsiteUrl;
    private String companyAddress;
    private String companySize;
}
