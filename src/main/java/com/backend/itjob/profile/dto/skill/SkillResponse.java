package com.backend.itjob.profile.dto.skill;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillResponse {
    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private String description;
    private Instant createdAt;
    private Instant updatedAt;
}
