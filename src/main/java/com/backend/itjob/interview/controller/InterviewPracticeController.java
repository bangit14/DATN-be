package com.backend.itjob.interview.controller;

import com.backend.itjob.interview.dto.InterviewQuestionDetailResponse;
import com.backend.itjob.interview.dto.InterviewQuestionSummaryResponse;
import com.backend.itjob.interview.service.InterviewPracticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/interview-practice")
@RequiredArgsConstructor
public class InterviewPracticeController {

    private final InterviewPracticeService interviewPracticeService;

    @GetMapping("/questions")
    public ResponseEntity<List<InterviewQuestionSummaryResponse>> getQuestions(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String keyword
    ) {
        return ResponseEntity.ok(interviewPracticeService.findQuestions(category, difficulty, keyword));
    }

    @GetMapping("/questions/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(interviewPracticeService.findCategories());
    }

    @GetMapping("/questions/{questionId}")
    public ResponseEntity<InterviewQuestionDetailResponse> getQuestionDetail(
            @PathVariable UUID questionId
    ) {
        return ResponseEntity.ok(interviewPracticeService.findQuestionDetail(questionId));
    }
}
