package com.backend.itjob.application.dto.response;

import com.backend.itjob.application.enums.ApplicationStatus;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class ApplicationResponse {
    private Long id;

    private Long jobPostId;
    private String jobTitle;
    private String companyName;

    private Long candidateUserId;
    private String candidateName;
    private String candidateAvatar;
    private String candidateHeadline;

    private Long cvId;
    private String cvUrl;
    private String coverLetter;

    private ApplicationStatus status;
    private String note;
    private Instant appliedAt;
    private Instant viewedAt;
    private Instant updatedAt;

    /** PENDING | DONE | FAILED; matchScore is 0..1 and only set once DONE. */
    private String matchStatus;
    private BigDecimal matchScore;
    /** CORAL grade 0..3 and the model's plain-text explanation, set together with matchScore. */
    private Integer matchLevel;
    private String matchExplanation;
}