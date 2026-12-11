package com.backend.itjob.profile.service;

import com.backend.itjob.profile.dto.request.candidate.skill.CandidateSkillCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.skill.CandidateSkillUpdateRequest;
import com.backend.itjob.profile.dto.response.candidate.skill.CandidateSkillResponse;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.profile.entity.CandidateSkill;

public interface CandidateSkillService extends IService<CandidateSkill> {
    CandidateSkillResponse create(Long userId, CandidateSkillCreateRequest request);

    CandidateSkillResponse update(Long userId, Long candidateSkillId, CandidateSkillUpdateRequest request);

    void delete(Long userId, Long candidateSkillId);

    List<CandidateSkillResponse> getAllByCandidate(Long userId);
}
