package com.backend.itjob.profile.dto.response;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyResponse {
    private Long id;
    private String name;
    private String industry;
    private String description;
    private String logoUrl;
    private String websiteUrl;
    private String address;
    private String companySize;
    private Instant createdAt;
    private Instant updatedAt;
}
