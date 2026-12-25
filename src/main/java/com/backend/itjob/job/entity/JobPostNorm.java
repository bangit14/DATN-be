package com.backend.itjob.job.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.backend.itjob.common.config.PostgresJsonbTypeHandler;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "job_norms", autoResultMap = true)
public class JobPostNorm {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("job_id")
    private Long jobId;

    @TableField(exist = false)
    private JobPost jobPost;

    @TableField(value = "skills_norm", typeHandler = PostgresJsonbTypeHandler.class)
    @Builder.Default
    private List<String> skillsNorm = new ArrayList<>();

    // ALWAYS: a value the edited post no longer has must be cleared
    @TableField(value = "experience_years_min", updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal experienceYearsMin;

    @TableField(value = "experience_years_max", updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal experienceYearsMax;

    @TableField("experience_level")
    private String experienceLevel;

    @TableField(value = "education_levels", typeHandler = PostgresJsonbTypeHandler.class)
    @Builder.Default
    private List<String> educationLevels = new ArrayList<>();

    @TableField(value = "majors", typeHandler = PostgresJsonbTypeHandler.class)
    @Builder.Default
    private List<String> majors = new ArrayList<>();

    @TableField(value = "domains", typeHandler = PostgresJsonbTypeHandler.class)
    @Builder.Default
    private List<String> domains = new ArrayList<>();

    @TableField(value = "work_modes_norm", typeHandler = PostgresJsonbTypeHandler.class)
    @Builder.Default
    private List<String> workModesNorm = new ArrayList<>();

    @TableField(value = "locations_norm", typeHandler = PostgresJsonbTypeHandler.class)
    @Builder.Default
    private List<String> locationsNorm = new ArrayList<>();

    @TableField("lat")
    private Double lat;

    @TableField("lon")
    private Double lon;

    @TableField("duration_norm_months")
    private BigDecimal durationNormMonths;

    @TableField("model_version")
    private String modelVersion;

    @TableField("processed_at")
    private OffsetDateTime processedAt;
}
