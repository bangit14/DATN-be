package com.backend.itjob.profile.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.backend.itjob.profile.enums.Degree;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@TableName("candidate_educations")
@Data
public class Education {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long candidateId;

    @TableField(exist = false)
    private Candidate candidate;

    @TableField("school_name")
    private String school;

    private String major;

    private Degree degree;

    private Float gpa;

    private BigDecimal gpaScale = BigDecimal.valueOf(4.0);

    private Boolean isCurrent = false;

    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    private Instant createdAt;

    private Instant updatedAt;
}
