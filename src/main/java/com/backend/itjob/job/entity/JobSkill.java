package com.backend.itjob.job.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.backend.itjob.job.enums.ImportanceLevel;
import lombok.*;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("job_skills")
public class JobSkill {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("job_id")
    private Long jobId;

    @TableField(exist = false)
    private JobPost jobPost;

    @TableField("skill_id")
    private Long skillId;

    @TableField("importance_level")
    private ImportanceLevel importanceLevel;

    @TableField("note")
    private String note;
}
