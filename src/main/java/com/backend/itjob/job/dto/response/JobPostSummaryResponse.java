package com.backend.itjob.job.dto.response;

import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.enums.WorkMode;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPostSummaryResponse {
    private Long id;
    private String title;
    private String position;
    private String location;
    private String description;
    private WorkMode workMode;
    private PostStatus status;
    private int viewCount;
    private int applicationCount;
    private String removedReason;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private boolean salaryNegotiable;
    private String currency;
    private Instant expiredAt;
    private Instant createdAt;
    private Long companyId;
    private String companyName;
    private String companyLogo;
}
