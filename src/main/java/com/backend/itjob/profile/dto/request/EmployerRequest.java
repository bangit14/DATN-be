package com.backend.itjob.profile.dto.request;

import com.backend.itjob.profile.enums.Gender;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployerRequest {
    private String name;
    private Gender gender;
    private String position;

    // phục vụ join company trong onboarding
    private Long companyId;
}