package com.backend.itjob.cv.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TalentPoolMatchResponse {
    private Long jobPostId;
    private String jobTitle;
    private boolean scanning;
    private int totalCandidates;
    private int scoredCount;
    private int matchedCount;
    private OffsetDateTime lastMatchedAt;
    private List<EmployerCvResponse> list;
}
