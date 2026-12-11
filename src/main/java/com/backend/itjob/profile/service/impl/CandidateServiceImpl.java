package com.backend.itjob.profile.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.itjob.common.core.base.BaseService;
import com.backend.itjob.profile.dto.request.AutoCreateProfileRequest;
import com.backend.itjob.profile.dto.request.candidate.CandidateUpdateRequest;
import com.backend.itjob.profile.dto.response.candidate.CandidateResponse;
import com.backend.itjob.profile.dto.response.candidate.VisibilityResponse;
import com.backend.itjob.profile.entity.*;
import com.backend.itjob.profile.enums.ErrorCode;
import com.backend.itjob.profile.exception.AppException;
import com.backend.itjob.profile.mapper.CandidateMapper;
import com.backend.itjob.profile.mapper.db.*;
import com.backend.itjob.profile.service.CandidateService;
import com.backend.itjob.profile.service.CandidateSkillService;
import com.backend.itjob.common.storage.S3FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CandidateServiceImpl extends BaseService<CandidateDbMapper, Candidate> implements CandidateService {

    private final CandidateDbMapper candidateDbMapper;
    private final EducationDbMapper educationDbMapper;
    private final ExperienceDbMapper experienceDbMapper;
    private final CandidateMapper candidateMapper;
    private final CandidateSkillService candidateSkillService;
    private final S3FileStorageService s3FileStorageService;

    private void populateRelations(Candidate candidate) {
        if (candidate == null || candidate.getId() == null) return;
        Long candidateId = candidate.getId();
        candidate.setEducations(new HashSet<>(educationDbMapper.selectList(
                new LambdaQueryWrapper<Education>().eq(Education::getCandidateId, candidateId)
        )));
        candidate.setExperiences(new HashSet<>(experienceDbMapper.selectList(
                new LambdaQueryWrapper<Experience>().eq(Experience::getCandidateId, candidateId)
        )));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("isAuthenticated()")
    public CandidateResponse getByUserId(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        Candidate profile = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (profile == null) {
            profile = new Candidate();
            profile.setUserId(userId);
            profile.setFullName("Ứng viên");
            profile.setHeadline("Ứng viên tìm việc");
            profile.setOpenToWork(true);
            profile.setProfileVisibility("PUBLIC");
            profile.setPublicProfile(true);
            profile.setCreatedAt(Instant.now());
            profile.setUpdatedAt(Instant.now());
            candidateDbMapper.insert(profile);
            log.info("Auto-initialized candidate profile for userId={}", userId);
        }

        populateRelations(profile);

        CandidateResponse response = toResponse(profile);
        response.setSkills(candidateSkillService.getAllByCandidate(userId));

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasRole('CANDIDATE')")
    public CandidateResponse updateProfile(Long userId, CandidateUpdateRequest request) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(request, "request must not be null");
        log.info("Updating candidate profile for userId={}", userId);

        Candidate candidate = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (candidate == null) {
            throw new AppException(ErrorCode.CANDIDATE_NOT_FOUND);
        }

        candidateMapper.updateEntity(candidate, request);
        candidate.setUpdatedAt(Instant.now());
        candidateDbMapper.updateById(candidate);

        populateRelations(candidate);

        CandidateResponse response = toResponse(candidate);
        response.setSkills(candidateSkillService.getAllByCandidate(userId));

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasRole('CANDIDATE')")
    public VisibilityResponse updateVisibility(Long userId, boolean isPublic) {
        Objects.requireNonNull(userId, "userId must not be null");
        Candidate candidate = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (candidate == null) {
            throw new AppException(ErrorCode.CANDIDATE_NOT_FOUND);
        }

        candidate.setPublicProfile(isPublic);
        candidate.setProfileVisibility(isPublic ? "PUBLIC" : "PRIVATE");
        candidate.setUpdatedAt(Instant.now());
        candidateDbMapper.updateById(candidate);

        return VisibilityResponse.builder()
                .id(candidate.getId())
                .userId(candidate.getUserId())
                .publicProfile(isPublic)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateResponse getPublicProfile(Long viewerUserId, Long targetUserId) {
        Objects.requireNonNull(targetUserId, "targetUserId must not be null");
        Candidate profile = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, targetUserId)
        );
        if (profile == null) {
            throw new AppException(ErrorCode.CANDIDATE_NOT_FOUND);
        }

        if (!profile.isPublicProfile() && !"PUBLIC".equalsIgnoreCase(profile.getProfileVisibility())) {
            throw new AppException(ErrorCode.FORBIDDEN, "Hồ sơ này không được công khai");
        }

        populateRelations(profile);

        CandidateResponse response = toResponse(profile);
        response.setSkills(candidateSkillService.getAllByCandidate(profile.getUserId()));

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoCreateProfile(AutoCreateProfileRequest request) {
        Objects.requireNonNull(request, "AutoCreateProfileRequest must not be null");
        autoCreateProfile(request.getUserId(), request.getFullName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoCreateProfile(Long userId, String fullName) {
        Objects.requireNonNull(userId, "userId must not be null");
        boolean exists = candidateDbMapper.exists(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (exists) {
            log.warn("Candidate profile already exists for userId={}", userId);
            return;
        }

        Candidate profile = new Candidate();
        // MyBatis-Plus ASSIGN_UUID generates a String; this entity uses java.util.Long.
        // Set the Long explicitly so PostgreSQL receives a proper Long value.
        profile.setUserId(userId);
        profile.setFullName(fullName != null ? fullName : "Ứng viên");
        profile.setHeadline("Ứng viên tìm việc");
        profile.setOpenToWork(true);
        profile.setProfileVisibility("PUBLIC");
        profile.setPublicProfile(true);
        profile.setCreatedAt(Instant.now());
        profile.setUpdatedAt(Instant.now());

        candidateDbMapper.insert(profile);
        log.info("Auto-created candidate profile for userId={}", userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CandidateResponse> getBasicInfoBatch(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) return Collections.emptyList();

        List<Candidate> candidates = candidateDbMapper.selectList(
                new LambdaQueryWrapper<Candidate>().in(Candidate::getUserId, userIds)
        );
        if (candidates == null || candidates.isEmpty()) return Collections.emptyList();
        return candidates.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public String getFullNameByUserId(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        Candidate candidate = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        return candidate != null ? candidate.getFullName() : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasRole('CANDIDATE')")
    public CandidateResponse updateAvatarUrl(Long userId, String avatarUrl) {
        Objects.requireNonNull(userId, "userId must not be null");
        Candidate candidate = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (candidate == null) {
            throw new AppException(ErrorCode.CANDIDATE_NOT_FOUND);
        }
        candidate.setAvatarUrl(avatarUrl);
        candidate.setUpdatedAt(Instant.now());
        candidateDbMapper.updateById(candidate);

        populateRelations(candidate);
        CandidateResponse response = toResponse(candidate);
        response.setSkills(candidateSkillService.getAllByCandidate(userId));
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasRole('CANDIDATE')")
    public void updateCvUrl(Long userId, String cvUrl) {
        Objects.requireNonNull(userId, "userId must not be null");
        Candidate candidate = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (candidate == null) {
            throw new AppException(ErrorCode.CANDIDATE_NOT_FOUND);
        }
        candidate.setCvUrl(cvUrl);
        candidate.setUpdatedAt(Instant.now());
        candidateDbMapper.updateById(candidate);
    }

    /** Maps database keys to short-lived URLs at the API boundary. */
    private CandidateResponse toResponse(Candidate candidate) {
        CandidateResponse response = candidateMapper.toResponse(candidate);
        response.setAvatarUrl(s3FileStorageService.presignedUrl(candidate.getAvatarUrl()));
        response.setCvUrl(s3FileStorageService.presignedUrl(candidate.getCvUrl()));
        return response;
    }
}
