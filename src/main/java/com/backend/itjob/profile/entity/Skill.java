package com.backend.itjob.profile.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.Instant;

@TableName("skills")
@Data
public class Skill {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String slug;

    private Long categoryId;

    @TableField(exist = false)
    private SkillCategory category;

    private String description;

    private Boolean isActive = true;

    private Instant createdAt;

    private Instant updatedAt;
}
