package com.backend.itjob.profile.entity;

import com.backend.itjob.profile.enums.SocialType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.time.Instant;

/** Embedded JSONB item stored inside candidate_profiles.social_links. */
@Data
public class SocialLink {
    private Long id;

    private Long candidateId;

    @JsonIgnore
    private Candidate candidate;

    private SocialType platform;

    private String url;

    private Instant createdAt;

    private Instant updatedAt;
}
