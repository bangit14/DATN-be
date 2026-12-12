package com.backend.itjob.profile.dto.response.candidate.skill;

import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateSkillResponse {
    private Long id;
    private Long skillId;
    private String skillName;
    private String categoryName;
    private String level;
    private Integer yearsOfExperience;
}
