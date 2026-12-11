package com.backend.itjob.profile.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.Instant;

@TableName("candidate_skills")
@Data
public class CandidateSkill {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long candidateId;

    @TableField(exist = false)
    private Candidate candidate;

    private Long skillId;

    @TableField(exist = false)
    private Skill skill;

    private String level;

    private Integer yearsOfExperience;

    private Instant createdAt;

    private Instant updatedAt;
}
