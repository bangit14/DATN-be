package com.backend.itjob.job.dto.response;

import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.enums.WorkMode;
import lombok.*;

import java.time.Instant;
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
    private String duration;
    private String location;
    private WorkMode workMode;
    private PostStatus status;

    private Long companyId;
    private Long postedBy;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant expiredAt;

    private List<JobSkillResponse> skills;
}
