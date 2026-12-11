package com.backend.itjob.application.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("application_histories")
public class ApplicationStatusHistory {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("application_id")
    private Long applicationId;

    @TableField(exist = false)
    private Application application;

    @TableField("from_status")
    private String fromStatus;

    @TableField("to_status")
    private String toStatus;

    @TableField("changed_by")
    private Long changedBy;

    @TableField("note")
    private String note;

    @TableField(value = "changed_at", fill = FieldFill.INSERT)
    private Instant changedAt;
}
