package com.backend.itjob.application.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.backend.itjob.application.enums.ApplicationStatus;
import com.backend.itjob.common.config.PostgresJsonbTypeHandler;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName(value = "applications", autoResultMap = true)
public class Application {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("job_id")
    private Long jobPostId;

    @TableField("employer_user_id")
    private Long employerId;

    @TableField("company_id")
    private Long companyId;

    @TableField("candidate_user_id")
    private Long candidateUserId;

    @TableField("cv_id")
    private Long cvId;

    @TableField("cv_file_key_snapshot")
    private String cvFileKeySnapshot;

    @TableField("cv_raw_text_snapshot")
    private String cvRawTextSnapshot;

    @Builder.Default
    @TableField("apply_count")
    private int applyCount = 1;

    @TableField("status")
    private ApplicationStatus status;

    @TableField("note")
    private String note;

    @Builder.Default
    @TableField(value = "hr_notes", typeHandler = PostgresJsonbTypeHandler.class)
    private List<Map<String, Object>> hrNotes = new ArrayList<>();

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

    /** AI level 0..2 (api.md): 0 No Fit, 1 Potential Fit, 2 Good Fit. */
    @TableField("match_level")
    private Integer matchLevel;

    @TableField("match_explanation")
    private String matchExplanation;

    @TableField("match_model_version")
    private String matchModelVersion;

    /** SHA-256 of the JD text the score was computed against (JdIndexer.hash): differs once the JD is edited. */
    @TableField("jd_hash")
    private String jdHash;

    @TableField("match_error")
    private String matchError;

    @TableField("matched_at")
    private Instant matchedAt;
}
