package com.backend.itjob.job.dto.response;

import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.enums.WorkMode;
import lombok.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPostResponse {
    private UUID id;
    private String title;
    private String position;
    private String description;
    private String requirements;
    private String benefits;
    private String level;
    private String jdText;
    private String duration;
    private String location;
    private WorkMode workMode;
    private PostStatus status;
    /** AI processing of the JD: PENDING | DONE | FAILED, null before approval. */
    private String aiStatus;

    private UUID companyId;
    private UUID postedBy;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant expiredAt;

    private List<JobSkillResponse> skills;
}
