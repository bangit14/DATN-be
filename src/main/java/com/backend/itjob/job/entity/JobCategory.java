package com.backend.itjob.job.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("job_categories")
public class JobCategory {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("name")
    private String name;

    @TableField("slug")
    private String slug;

    @TableField("parent_id")
    private Long parentId;
}
