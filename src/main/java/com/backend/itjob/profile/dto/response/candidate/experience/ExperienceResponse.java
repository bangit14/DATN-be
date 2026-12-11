package com.backend.itjob.profile.dto.response.candidate.experience;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExperienceResponse {
    private Long id;
    private String companyName;
    private String position;
    private String description;
    private String achievement;
    private boolean current;
    private LocalDate startDate;
    private LocalDate endDate;
}
