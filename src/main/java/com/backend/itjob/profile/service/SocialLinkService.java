package com.backend.itjob.profile.service;

import com.backend.itjob.profile.dto.request.candidate.social.SocialLinkCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.social.SocialLinkUpdateRequest;
import com.backend.itjob.profile.dto.response.candidate.social.SocialLinkResponse;

import java.util.List;

public interface SocialLinkService {
    SocialLinkResponse create(Long userId, SocialLinkCreateRequest request);

    SocialLinkResponse update(Long userId, Long linkId, SocialLinkUpdateRequest request);

    void delete(Long userId, Long linkId);

    List<SocialLinkResponse> getAllByCandidate(Long userId);
}
