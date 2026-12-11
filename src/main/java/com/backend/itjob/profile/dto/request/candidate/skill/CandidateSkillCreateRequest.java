package com.backend.itjob.profile.dto.request.candidate.skill;

import jakarta.validation.constraints.NotNull;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateSkillCreateRequest {
    @NotNull(message = "Skill ID không được để trống")
    private Long skillId;
    private String level;
}
