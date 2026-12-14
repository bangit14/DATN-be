package com.backend.itjob.cv.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CvDetailDto {

    private Long id;
    private Long candidateUserId;
    private String cvName;
    private String templateKey;
    private String contentJson;
    /** Plain text used by AI matching (recruitment-service). */
    private String rawText;
    private String cvUrl;
    private String pdfUrl;
    private boolean isDefault;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
