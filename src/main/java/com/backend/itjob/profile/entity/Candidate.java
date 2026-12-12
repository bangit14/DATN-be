package com.backend.itjob.profile.entity;


import com.baomidou.mybatisplus.annotation.*;
import com.backend.itjob.common.config.PostgresJsonbTypeHandler;
import com.backend.itjob.profile.mapper.ProjectListTypeHandler;
import com.backend.itjob.profile.enums.Gender;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@TableName(value = "candidate_profiles", autoResultMap = true)
@Data
public class Candidate {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String fullName;

    /** S3 object key. The API response exposes a short-lived presigned URL. */
    @TableField("avatar_key")
    private String avatarUrl;

    /** S3 object key. The API response exposes a short-lived presigned URL. */
    @TableField("cv_key")
    private String cvUrl;

    private String cvText;

    private String headline;

    private LocalDate dob;

    private Gender gender;

    private String phone;

    private String address;

    private String bio;

    private String summary;

    private Integer experienceYears;

    private BigDecimal currentSalary;

    private BigDecimal expectedSalaryMin;

    private BigDecimal expectedSalaryMax;

    private String salaryCurrency = "VND";

    private Long desiredIndustryId;

    @TableField("is_open_to_work")
    private boolean openToWork = true;

    private String profileVisibility = "PUBLIC";

    private boolean publicProfile = true;

    private Instant createdAt;

    private Instant updatedAt;

    @TableField(exist = false)
    private Set<Education> educations = new HashSet<>();

    @TableField(exist = false)
    private Set<Experience> experiences = new HashSet<>();

    @TableField(exist = false)
    private Set<CandidateSkill> skills = new HashSet<>();

    @TableField(value = "projects", typeHandler = ProjectListTypeHandler.class)
    private List<Project> projects = new ArrayList<>();

    /** Foreign languages as [{name, level}]. */
    @TableField(value = "languages", typeHandler = PostgresJsonbTypeHandler.class)
    private List<Map<String, String>> languages = new ArrayList<>();

    @TableField(value = "certifications", typeHandler = PostgresJsonbTypeHandler.class)
    private List<CandidateCertification> certifications = new ArrayList<>();

    @TableField(value = "social_links", typeHandler = PostgresJsonbTypeHandler.class)
    private List<SocialLink> socialLinks = new ArrayList<>();

    @TableField(value = "saved_job_ids", typeHandler = PostgresJsonbTypeHandler.class)
    private List<Long> savedJobIds = new ArrayList<>();
}
