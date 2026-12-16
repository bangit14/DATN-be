package com.backend.itjob.cv.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("talent_pool_matches")
public class TalentPoolMatch {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("job_id")
    private Long jobId;

    @TableField("cv_id")
    private Long cvId;

    @TableField("candidate_user_id")
    private Long candidateUserId;

    @TableField("jd_hash")
    private String jdHash;

    @TableField("match_status")
    private String matchStatus;

    @TableField("match_score")
    private Double matchScore;

    @TableField("match_level")
    private Integer matchLevel;

    @TableField("match_explanation")
    private String matchExplanation;

    @TableField("match_model_version")
    private String matchModelVersion;

    @TableField("matched_at")
    private OffsetDateTime matchedAt;

    @TableField("updated_at")
    private OffsetDateTime updatedAt;
}
