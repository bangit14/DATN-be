package com.backend.itjob.cv.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("cvs")
public class CV {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long candidateUserId;

    @TableField("cv_name")
    private String cvName;

    @TableField("template_id")
    private Long templateId;

    @TableField("template_key")
    private String templateKey;

    @TableField("content_json")
    private String contentJson;

    /** S3 object key; response DTO exposes a presigned URL. */
    @TableField("pdf_key")
    private String pdfUrl;

    /** S3 object key; response DTO exposes a presigned URL. */
    @TableField("cv_key")
    private String cvUrl;

    @Builder.Default
    @TableField("is_default")
    private boolean isDefault = false;

    @TableField("raw_text")
    private String rawText;

    @TableField("file_hash")
    private String fileHash;

    @TableField("deleted_at")
    private OffsetDateTime deletedAt;

    @TableField("nlp_status")
    private String nlpStatus;

    @TableField("processed_at")
    private OffsetDateTime processedAt;

    @Builder.Default
    @TableField("created_at")
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Builder.Default
    @TableField("updated_at")
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @TableField(exist = false)
    private CvNorm cvNorm;

    // Owner's public profile, filled only by the employer CV search query.
    @TableField(exist = false)
    private String candidateName;
    @TableField(exist = false)
    private String candidateHeadline;
    @TableField(exist = false)
    private String candidateAddress;
    @TableField(exist = false)
    private String candidateAvatarKey;
    @TableField(exist = false)
    private Integer candidateExperienceYears;
    @TableField(exist = false)
    private Boolean candidateOpenToWork;
    /** Skill names joined with "||". */
    @TableField(exist = false)
    private String candidateSkills;
}
