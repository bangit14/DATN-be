package com.backend.itjob.profile.dto.request.candidate.skill;

import jakarta.validation.constraints.Min;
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

    @Min(value = 0, message = "Số năm kinh nghiệm không được âm")
    private Integer yearsOfExperience;
}
