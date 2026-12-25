package com.backend.itjob.cv.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.backend.itjob.common.config.PostgresJsonbTypeHandler;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "cvId")
@TableName(value = "cv_norms", autoResultMap = true)
public class CvNorm {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("cv_id")
    private Long cvId;

    @TableField(exist = false)
    private CV cv;

    // ALWAYS: a value the edited CV no longer has must be cleared
    @TableField(value = "years_total", updateStrategy = FieldStrategy.ALWAYS)
    private Double yearsTotal;

    @TableField(value = "experience_titles", typeHandler = PostgresJsonbTypeHandler.class)
    @Builder.Default
    private List<String> experienceTitles = new ArrayList<>();

    @TableField(value = "experience_areas", typeHandler = PostgresJsonbTypeHandler.class)
    @Builder.Default
    private List<String> experienceAreas = new ArrayList<>();

    @TableField(value = "education_level", updateStrategy = FieldStrategy.ALWAYS)
    private String educationLevel;

    @TableField(value = "education_majors", typeHandler = PostgresJsonbTypeHandler.class)
    @Builder.Default
    private List<String> educationMajors = new ArrayList<>();

    @TableField(value = "skills_norm", typeHandler = PostgresJsonbTypeHandler.class)
    @Builder.Default
    private List<String> skillsNorm = new ArrayList<>();

    @TableField("model_version")
    private String modelVersion;

    @TableField("processed_at")
    private OffsetDateTime processedAt;
}
