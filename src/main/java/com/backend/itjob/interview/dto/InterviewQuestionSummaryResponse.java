package com.backend.itjob.interview.dto;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class InterviewQuestionSummaryResponse {
    UUID id;
    String category;
    String level;
    String difficulty;
    String question;
    String hint;
}
