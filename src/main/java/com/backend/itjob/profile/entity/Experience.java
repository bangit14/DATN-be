package com.backend.itjob.profile.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@TableName("candidate_experiences")
@Data
public class Experience {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long candidateId;

    @TableField(exist = false)
    private Candidate candidate;

    private String companyName;

    private String position;

    private String description;

    private String achievement;

    private LocalDate startDate;

    private LocalDate endDate;

    private Boolean isCurrent;

    private Instant createdAt;

    private Instant updatedAt;
}
