package com.backend.itjob.application.dto.request;

import lombok.Data;

@Data
public class ApplyRequest {
    private Long jobPostId;
    private Long cvId;
    private String coverLetter;
}