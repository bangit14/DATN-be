package com.backend.itjob.profile.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.backend.itjob.common.config.PostgresJsonbTypeHandler;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@TableName(value = "companies", autoResultMap = true)
@Data
public class Company {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String slug;

    private String taxCode;

    private String industry;

    private Long industryId;

    private String description;

    private String logoUrl;

    private String coverImageUrl;

    private String websiteUrl;

    private String address;

    private String companySize;

    private String status = "ACTIVE";

    private Integer foundedYear;

    private String benefits;

    private String verificationStatus = "PENDING"; // PENDING | VERIFIED | REJECTED

    private String businessLicenseKey;

    private Instant verifiedAt;

    private Long verifiedBy;

    private String rejectionReason;

    private Instant createdAt;

    private Instant updatedAt;

    @TableField(exist = false)
    private List<Employer> employers = new ArrayList<>();

    @TableField(value = "images", typeHandler = PostgresJsonbTypeHandler.class)
    private List<CompanyImage> images = new ArrayList<>();
}
