package com.backend.itjob.profile.service;

import com.backend.itjob.profile.dto.request.candidate.CandidateUpdateRequest;
import com.backend.itjob.profile.dto.response.candidate.CandidateResponse;
import com.backend.itjob.profile.dto.response.candidate.VisibilityResponse;

import java.util.List;

import com.backend.itjob.common.core.base.IBaseService;
import com.backend.itjob.profile.entity.Candidate;

public interface CandidateService extends IBaseService<Candidate> {
    CandidateResponse getByUserId(Long userId);

    CandidateResponse updateProfile(Long userId, CandidateUpdateRequest request);

    VisibilityResponse updateVisibility(Long userId, boolean isPublic);

    CandidateResponse getPublicProfile(Long viewerUserId, Long targetUserId);

    void autoCreateProfile(com.backend.itjob.profile.dto.request.AutoCreateProfileRequest request);
    void autoCreateProfile(Long userId, String fullName);

    List<CandidateResponse> getBasicInfoBatch(List<Long> userIds);

    String getFullNameByUserId(Long userId);

    CandidateResponse updateAvatarUrl(Long userId, String avatarUrl);

    void updateCvUrl(Long userId, String cvUrl);
}
