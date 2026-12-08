package com.backend.itjob.interview.service;

import com.backend.itjob.interview.dto.InterviewQuestionDetailResponse;
import com.backend.itjob.interview.dto.InterviewQuestionSummaryResponse;

import java.util.List;
import java.util.UUID;

public interface InterviewPracticeService {

    List<InterviewQuestionSummaryResponse> findQuestions(String category, String difficulty, String keyword);

    List<String> findCategories();

    InterviewQuestionDetailResponse findQuestionDetail(UUID questionId);
}
