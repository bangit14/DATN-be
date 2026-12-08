package com.backend.itjob.application.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.backend.itjob.application.enums.ApplicationStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("applications")
public class Application {

    @TableId(type = IdType.ASSIGN_UUID)
    private UUID id;

    @TableField("job_post_id")
    private UUID jobPostId;

    @TableField("employer_id")
    private UUID employerId;

    @TableField("student_id")
    private UUID studentId;

    @TableField("cv_id")
    private Long cvId;

    @Builder.Default
    @TableField("apply_count")
    private int applyCount = 1;

    @TableField("status")
    private ApplicationStatus status;

    @TableField("note")
    private String note;

    @TableField("cover_letter")
    private String coverLetter;

    @TableField(value = "applied_at", fill = FieldFill.INSERT)
    private Instant appliedAt;

    @TableField("viewed_at")
    private Instant viewedAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private Instant updatedAt;

    /** PENDING -> DONE | FAILED; kept apart from {@code status}, which tracks the hiring pipeline. */
    @TableField("match_status")
    private String matchStatus;

    @TableField("match_score")
    private BigDecimal matchScore;

    /** CORAL grade 0..3 from the AI pipeline: 0 not a fit .. 3 good fit. */
    @TableField("match_level")
    private Integer matchLevel;

    @TableField("match_explanation")
    private String matchExplanation;

    /** Keys of ai.documents (same database, schema ai) for this JD/CV pair; join ai.results on them. */
    /** job_posts.jd_hash the score was computed against: differs from the post's once the JD is edited. */
    @TableField("jd_hash")
    private String jdHash;

    @TableField("ai_cv_id")
    private String aiCvId;

    @TableField("match_error")
    private String matchError;

    @TableField("matched_at")
    private Instant matchedAt;
}
