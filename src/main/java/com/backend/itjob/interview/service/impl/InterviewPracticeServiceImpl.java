package com.backend.itjob.interview.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.itjob.interview.dto.InterviewQuestionDetailResponse;
import com.backend.itjob.interview.dto.InterviewQuestionSummaryResponse;
import com.backend.itjob.interview.entity.InterviewPracticeQuestion;
import com.backend.itjob.interview.mapper.InterviewPracticeQuestionMapper;
import com.backend.itjob.interview.service.InterviewPracticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InterviewPracticeServiceImpl implements InterviewPracticeService {

    private final InterviewPracticeQuestionMapper questionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<InterviewQuestionSummaryResponse> findQuestions(String category, String difficulty, String keyword) {
        LambdaQueryWrapper<InterviewPracticeQuestion> query = new LambdaQueryWrapper<InterviewPracticeQuestion>()
                .eq(InterviewPracticeQuestion::isActive, true)
                .orderByAsc(InterviewPracticeQuestion::getDisplayOrder)
                .orderByDesc(InterviewPracticeQuestion::getCreatedAt);

        if (hasText(category)) {
            query.eq(InterviewPracticeQuestion::getCategory, category.trim());
        }
        if (hasText(difficulty)) {
            query.eq(InterviewPracticeQuestion::getDifficulty, difficulty.trim());
        }
        if (hasText(keyword)) {
            String normalizedKeyword = keyword.trim();
            query.and(wrapper -> wrapper
                    .like(InterviewPracticeQuestion::getQuestion, normalizedKeyword)
                    .or()
                    .like(InterviewPracticeQuestion::getCategory, normalizedKeyword));
        }

        return questionMapper.selectList(query).stream()
                .map(this::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findCategories() {
        return questionMapper.selectObjs(new LambdaQueryWrapper<InterviewPracticeQuestion>()
                        .select(InterviewPracticeQuestion::getCategory)
                        .eq(InterviewPracticeQuestion::isActive, true)
                        .groupBy(InterviewPracticeQuestion::getCategory)
                        .orderByAsc(InterviewPracticeQuestion::getCategory))
                .stream()
                .map(String::valueOf)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewQuestionDetailResponse findQuestionDetail(UUID questionId) {
        InterviewPracticeQuestion question = questionMapper.selectOne(
                new LambdaQueryWrapper<InterviewPracticeQuestion>()
                        .eq(InterviewPracticeQuestion::getId, questionId)
                        .eq(InterviewPracticeQuestion::isActive, true)
        );
        if (question == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Interview practice question not found");
        }
        return toDetail(question);
    }

    private InterviewQuestionSummaryResponse toSummary(InterviewPracticeQuestion question) {
        return InterviewQuestionSummaryResponse.builder()
                .id(question.getId())
                .category(question.getCategory())
                .level(question.getLevel())
                .difficulty(question.getDifficulty())
                .question(question.getQuestion())
                .hint(question.getHint())
                .build();
    }

    private InterviewQuestionDetailResponse toDetail(InterviewPracticeQuestion question) {
        return InterviewQuestionDetailResponse.builder()
                .id(question.getId())
                .category(question.getCategory())
                .level(question.getLevel())
                .difficulty(question.getDifficulty())
                .question(question.getQuestion())
                .hint(question.getHint())
                .sampleAnswer(question.getSampleAnswer())
                .codeSnippet(question.getCodeSnippet())
                .build();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
