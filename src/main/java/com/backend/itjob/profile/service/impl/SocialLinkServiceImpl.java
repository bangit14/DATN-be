package com.backend.itjob.profile.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.itjob.profile.dto.request.candidate.social.SocialLinkCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.social.SocialLinkUpdateRequest;
import com.backend.itjob.profile.dto.response.candidate.social.SocialLinkResponse;
import com.backend.itjob.profile.entity.Candidate;
import com.backend.itjob.profile.entity.SocialLink;
import com.backend.itjob.profile.enums.ErrorCode;
import com.backend.itjob.profile.exception.AppException;
import com.backend.itjob.profile.mapper.SocialLinkMapper;
import com.backend.itjob.profile.mapper.db.CandidateDbMapper;
import com.backend.itjob.profile.service.SocialLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SocialLinkServiceImpl implements SocialLinkService {

    private final SocialLinkMapper socialLinkMapper;
    private final CandidateDbMapper candidateDbMapper;

    @Override
    @PreAuthorize("isAuthenticated()")
    public SocialLinkResponse create(Long userId, SocialLinkCreateRequest request) {
        Candidate candidate = findCandidateOrThrow(userId);
        List<SocialLink> links = mutableLinks(candidate);

        long nextId = links.stream()
                .map(SocialLink::getId)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L) + 1L;

        SocialLink socialLink = socialLinkMapper.toEntity(request);
        socialLink.setId(nextId);
        socialLink.setCandidateId(candidate.getId());
        Instant now = Instant.now();
        socialLink.setCreatedAt(now);
        socialLink.setUpdatedAt(now);

        links.add(socialLink);
        candidate.setSocialLinks(links);
        candidate.setUpdatedAt(now);
        candidateDbMapper.updateById(candidate);

        return socialLinkMapper.toResponse(socialLink);
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    public SocialLinkResponse update(Long userId, Long linkId, SocialLinkUpdateRequest request) {
        Candidate candidate = findCandidateOrThrow(userId);
        List<SocialLink> links = mutableLinks(candidate);

        SocialLink socialLink = links.stream()
                .filter(l -> Objects.equals(l.getId(), linkId))
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.SOCIAL_LINK_NOT_FOUND));

        socialLinkMapper.updateEntity(socialLink, request);
        Instant now = Instant.now();
        socialLink.setUpdatedAt(now);
        candidate.setSocialLinks(links);
        candidate.setUpdatedAt(now);
        candidateDbMapper.updateById(candidate);

        return socialLinkMapper.toResponse(socialLink);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("isAuthenticated()")
    public List<SocialLinkResponse> getAllByCandidate(Long userId) {
        Candidate candidate = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (candidate == null || candidate.getSocialLinks() == null) {
            return List.of();
        }
        return candidate.getSocialLinks().stream()
                .map(socialLinkMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    public void delete(Long userId, Long linkId) {
        Candidate candidate = findCandidateOrThrow(userId);
        List<SocialLink> links = mutableLinks(candidate);

        boolean removed = links.removeIf(l -> Objects.equals(l.getId(), linkId));
        if (!removed) {
            throw new AppException(ErrorCode.SOCIAL_LINK_NOT_FOUND);
        }

        candidate.setSocialLinks(links);
        candidate.setUpdatedAt(Instant.now());
        candidateDbMapper.updateById(candidate);
    }

    private Candidate findCandidateOrThrow(Long userId) {
        Candidate candidate = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (candidate == null) {
            throw new AppException(ErrorCode.CANDIDATE_NOT_FOUND);
        }
        return candidate;
    }

    private List<SocialLink> mutableLinks(Candidate candidate) {
        return candidate.getSocialLinks() != null ? new ArrayList<>(candidate.getSocialLinks()) : new ArrayList<>();
    }
}
