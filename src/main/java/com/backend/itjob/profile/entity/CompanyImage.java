package com.backend.itjob.profile.entity;

import lombok.*;

import java.time.Instant;

/** Embedded JSONB item stored inside companies.images. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyImage {
    private String imageUrl;
    private String imageKey;
    private String caption;
    @Builder.Default
    private Integer displayOrder = 0;
    private Instant createdAt;
}
