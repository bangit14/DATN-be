package com.backend.itjob.profile.service;

import com.backend.itjob.profile.dto.request.candidate.education.EducationCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.education.EducationUpdateRequest;
import com.backend.itjob.profile.dto.response.candidate.education.EducationResponse;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.profile.entity.Education;

public interface EducationService extends IService<Education> {
    EducationResponse create(Long userId, EducationCreateRequest request);

    EducationResponse update(Long userId, Long educationId, EducationUpdateRequest request);

    void delete(Long userId, Long educationId);

    List<EducationResponse> getAllByCandidate(Long userId);
}
