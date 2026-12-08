package com.backend.itjob.matching.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobMatchingResponse {

    private Long cvId;
    private int totalJobs;

    private List<JobMatchResult> results;
}
