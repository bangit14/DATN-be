package com.backend.itjob.application.dto.response;

import com.backend.itjob.application.enums.ApplicationStatus;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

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
    private String email;
    private String phone;
    private List<String> skills;
    private String gpa;
    private Integer experienceYears;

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
    /** AI fit level 0..2 (0 No Fit, 1 Potential Fit, 2 Good Fit) and plain-text explanation, set together with matchScore. */
    private Integer matchLevel;
    private String matchExplanation;
}