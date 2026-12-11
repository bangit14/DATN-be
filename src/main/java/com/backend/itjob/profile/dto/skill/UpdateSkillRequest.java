package com.backend.itjob.profile.dto.skill;

import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateSkillRequest {
    private String name;
    private Long categoryId;
    private String description;
}
