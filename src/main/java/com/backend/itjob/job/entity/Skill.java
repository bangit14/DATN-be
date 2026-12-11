package com.backend.itjob.job.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("skills")
public class Skill {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("name")
    private String name;

    @TableField("slug")
    private String slug;

    @TableField("category_id")
    private Long categoryId;

    @TableField("description")
    private String description;

    @Builder.Default
    @TableField("is_active")
    private Boolean isActive = true;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private Instant createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private Instant updatedAt;
}
