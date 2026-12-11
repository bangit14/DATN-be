package com.backend.itjob.matching.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobMatchResult {

    private Long internshipPostId;
    private Long companyId;

    private double score;

    private double skillScore;
    private List<String> matchedSkills;

    private Double distanceKm;
    private double locationScore;
}
