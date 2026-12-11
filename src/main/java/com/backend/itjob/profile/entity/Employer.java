package com.backend.itjob.profile.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.backend.itjob.profile.enums.Gender;
import lombok.*;

import java.time.Instant;

@TableName("employers")
@Data
public class Employer {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long companyId;

    @TableField(exist = false)
    private Company company;

    private String name;

    private String phone;

    private String avatarUrl;

    private Gender gender = Gender.UNKNOWN;

    private String position;

    @TableField("is_admin")
    private boolean admin = false;

    private String status = "ACTIVE";

    private Instant createdAt;

    private Instant updatedAt;
}