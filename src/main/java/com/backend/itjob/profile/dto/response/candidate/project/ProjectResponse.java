package com.backend.itjob.profile.dto.response.candidate.project;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectResponse {
    private Long id;
    private String projectName;
    private String role;
    private String projectUrl;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
}
