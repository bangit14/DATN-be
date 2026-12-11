package com.backend.itjob.profile.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Embedded JSONB item stored inside candidate_profiles.projects. */
@Data
public class Project {
    private Long id;

    private Long candidateId;

    @JsonIgnore
    private Candidate candidate;

    private String name;

    private String role;

    private String description;

    private String projectUrl;

    private String repoUrl;

    private List<String> technologies = new ArrayList<>();

    private LocalDate startDate;

    private LocalDate endDate;

    private Instant createdAt;

    private Instant updatedAt;
}
