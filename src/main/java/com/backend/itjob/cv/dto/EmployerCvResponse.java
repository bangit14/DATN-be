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
public class EmployerCvResponse {

    private Long id;
    private Long candidateUserId;
    private String fullName;
    private String headline;
    private String address;
    private String avatarUrl;
    private Integer experienceYears;
    private Boolean openToWork;
    private List<String> skills;
    private String cvName;
    private Long templateId;
    private String cvUrl;
    private String pdfUrl;
    private boolean isDefault;
    private String nlpStatus;
    private OffsetDateTime processedAt;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    // From CvNorm
    private Double yearsTotal;
    private String educationLevel;
    private String modelVersion;
    private List<String> skillsNorm;
    private List<String> experienceTitles;
    private List<String> experienceAreas;
    private List<String> educationMajors;

    // From AI Matching (Talent Pool background scoring)
    private String matchStatus;
    private Double matchScore;
    private Integer matchLevel;
    private String matchExplanation;
}
