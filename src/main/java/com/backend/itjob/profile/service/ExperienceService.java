package com.backend.itjob.profile.service;

import com.backend.itjob.profile.dto.request.candidate.experience.ExperienceCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.experience.ExperienceUpdateRequest;
import com.backend.itjob.profile.dto.response.candidate.experience.ExperienceResponse;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.profile.entity.Experience;

public interface ExperienceService extends IService<Experience> {
    ExperienceResponse create(Long userId, ExperienceCreateRequest request);

    ExperienceResponse update(Long userId, Long experienceId, ExperienceUpdateRequest request);

    void delete(Long userId, Long experienceId);

    List<ExperienceResponse> getAllByCandidate(Long userId);
}
