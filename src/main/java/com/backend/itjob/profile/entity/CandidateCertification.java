package com.backend.itjob.profile.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

/** Embedded JSONB item stored inside candidate_profiles.certifications. */
@Data
public class CandidateCertification {
    private Long id;

    private Long candidateId;

    @JsonIgnore
    private Candidate candidate;

    private String name;

    private String issuingOrganization;

    private LocalDate issueDate;

    private LocalDate expirationDate;

    private String credentialId;

    private String credentialUrl;

    private Instant createdAt;

    private Instant updatedAt;
}
