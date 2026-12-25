package com.backend.itjob.job.dto.response;

import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.enums.WorkMode;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPostResponse {
    private Long id;
    private String title;
    private String position;
    private String description;
    private String requirements;
    private String benefits;
    private String level;
    private String jdText;
    /** Set when an admin took the post down (status REJECTED). */
    private String removedReason;
    private String duration;
    private String location;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private boolean salaryNegotiable;
    private String currency;
    private int vacancies;
    private LocalDate deadline;
    private WorkMode workMode;
    private PostStatus status;
    private int viewCount;
    private int applicationCount;

    private Long companyId;
    private Long industryId;
    private Long postedBy;
    /** Filled for the admin detail only. */
    private String industryName;
    private String postedByEmail;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant expiredAt;

    private List<JobSkillResponse> skills;
}
