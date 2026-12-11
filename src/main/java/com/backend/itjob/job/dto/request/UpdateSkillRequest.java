package com.backend.itjob.job.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class UpdateSkillRequest {

    @NotBlank(message = "Skill name is required")
    private String name;

    private Long categoryId;

    private String description;
}
