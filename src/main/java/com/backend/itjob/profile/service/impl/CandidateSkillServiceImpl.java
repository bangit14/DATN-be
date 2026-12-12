package com.backend.itjob.profile.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.backend.itjob.profile.dto.request.candidate.skill.CandidateSkillCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.skill.CandidateSkillUpdateRequest;
import com.backend.itjob.profile.dto.response.candidate.skill.CandidateSkillResponse;
import com.backend.itjob.profile.entity.Candidate;
import com.backend.itjob.profile.entity.CandidateSkill;
import com.backend.itjob.profile.entity.Skill;
import com.backend.itjob.profile.enums.ErrorCode;
import com.backend.itjob.profile.exception.AppException;
import com.backend.itjob.profile.mapper.CandidateSkillMapper;
import com.backend.itjob.profile.mapper.db.CandidateDbMapper;
import com.backend.itjob.profile.mapper.db.CandidateSkillDbMapper;
import com.backend.itjob.profile.mapper.db.SkillDbMapper;
import com.backend.itjob.profile.service.CandidateSkillService;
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
public class CandidateSkillServiceImpl extends ServiceImpl<CandidateSkillDbMapper, CandidateSkill> implements CandidateSkillService {

    private final CandidateSkillDbMapper candidateSkillDbMapper;
    private final CandidateSkillMapper candidateSkillMapper;
    private final CandidateDbMapper candidateDbMapper;
    private final SkillDbMapper skillDbMapper;

    private String resolveLevel(String level, Integer yearsOfExperience) {
        if (level != null && !level.isBlank()) {
            return level.trim().toUpperCase();
        }
        if (yearsOfExperience == null || yearsOfExperience <= 1) {
            return "BEGINNER";
        }
        if (yearsOfExperience <= 3) {
            return "INTERMEDIATE";
        }
        if (yearsOfExperience <= 5) {
            return "ADVANCED";
        }
        return "EXPERT";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("isAuthenticated()")
    public CandidateSkillResponse create(Long userId, CandidateSkillCreateRequest request) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(request, "request must not be null");
        log.info("Adding skill to candidate userId={}", userId);

        Candidate candidate = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (candidate == null) {
            throw new AppException(ErrorCode.CANDIDATE_NOT_FOUND);
        }

        Skill skill = skillDbMapper.selectById(request.getSkillId());
        if (skill == null) {
            throw new AppException(ErrorCode.SKILL_NOT_FOUND);
        }

        boolean exists = candidateSkillDbMapper.exists(
                new LambdaQueryWrapper<CandidateSkill>()
                        .eq(CandidateSkill::getCandidateId, candidate.getId())
                        .eq(CandidateSkill::getSkillId, skill.getId())
        );

        if (exists) {
            throw new AppException(ErrorCode.CANDIDATE_SKILL_EXISTS);
        }

        CandidateSkill candidateSkill = new CandidateSkill();
        candidateSkill.setCandidateId(candidate.getId());
        candidateSkill.setSkillId(skill.getId());
        candidateSkill.setLevel(resolveLevel(request.getLevel(), request.getYearsOfExperience()));
        candidateSkill.setYearsOfExperience(request.getYearsOfExperience());
        candidateSkill.setCreatedAt(Instant.now());
        candidateSkill.setUpdatedAt(Instant.now());

        candidateSkillDbMapper.insert(candidateSkill);
        candidateSkill.setSkill(skill);

        return candidateSkillMapper.toResponse(candidateSkill);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("isAuthenticated()")
    public CandidateSkillResponse update(Long userId, Long candidateSkillId, CandidateSkillUpdateRequest request) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(candidateSkillId, "candidateSkillId must not be null");
        Objects.requireNonNull(request, "request must not be null");
        log.info("Updating candidate skill id={} for userId={}", candidateSkillId, userId);

        Candidate candidate = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (candidate == null) {
            throw new AppException(ErrorCode.CANDIDATE_NOT_FOUND);
        }

        CandidateSkill candidateSkill = candidateSkillDbMapper.selectOne(
                new LambdaQueryWrapper<CandidateSkill>()
                        .eq(CandidateSkill::getId, candidateSkillId)
                        .eq(CandidateSkill::getCandidateId, candidate.getId())
        );

        if (candidateSkill == null) {
            throw new AppException(ErrorCode.CANDIDATE_SKILL_NOT_FOUND);
        }

        if (request.getYearsOfExperience() != null) {
            candidateSkill.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getLevel() != null && !request.getLevel().isBlank()) {
            candidateSkill.setLevel(request.getLevel().trim().toUpperCase());
        } else if (request.getYearsOfExperience() != null) {
            candidateSkill.setLevel(resolveLevel(null, request.getYearsOfExperience()));
        }
        candidateSkill.setUpdatedAt(Instant.now());

        candidateSkillDbMapper.updateById(candidateSkill);
        candidateSkill.setSkill(skillDbMapper.selectById(candidateSkill.getSkillId()));

        return candidateSkillMapper.toResponse(candidateSkill);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("isAuthenticated()")
    public void delete(Long userId, Long candidateSkillId) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(candidateSkillId, "candidateSkillId must not be null");
        log.info("Deleting candidate skill id={} for userId={}", candidateSkillId, userId);

        Candidate candidate = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (candidate == null) {
            throw new AppException(ErrorCode.CANDIDATE_NOT_FOUND);
        }

        CandidateSkill candidateSkill = candidateSkillDbMapper.selectOne(
                new LambdaQueryWrapper<CandidateSkill>()
                        .eq(CandidateSkill::getId, candidateSkillId)
                        .eq(CandidateSkill::getCandidateId, candidate.getId())
        );

        if (candidateSkill == null) {
            throw new AppException(ErrorCode.CANDIDATE_SKILL_NOT_FOUND);
        }

        candidateSkillDbMapper.deleteById(candidateSkillId);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("isAuthenticated()")
    public List<CandidateSkillResponse> getAllByCandidate(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        Candidate candidate = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (candidate == null) {
            return Collections.emptyList();
        }

        List<CandidateSkill> candidateSkills = candidateSkillDbMapper.selectList(
                new LambdaQueryWrapper<CandidateSkill>().eq(CandidateSkill::getCandidateId, candidate.getId())
        );

        if (candidateSkills == null || candidateSkills.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> skillIds = candidateSkills.stream().map(CandidateSkill::getSkillId).toList();
        List<Skill> skills = skillDbMapper.selectBatchIds(skillIds);
        if (skills != null) {
            Map<Long, Skill> skillMap = skills.stream().collect(Collectors.toMap(Skill::getId, s -> s, (a, b) -> a));
            candidateSkills.forEach(cs -> cs.setSkill(skillMap.get(cs.getSkillId())));
        }

        return candidateSkills.stream()
                .map(candidateSkillMapper::toResponse)
                .collect(Collectors.toList());
    }
}
