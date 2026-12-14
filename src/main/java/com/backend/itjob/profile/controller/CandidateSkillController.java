package com.backend.itjob.profile.controller;

import com.backend.itjob.profile.dto.request.candidate.skill.CandidateSkillCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.skill.CandidateSkillUpdateRequest;
import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.profile.dto.response.candidate.skill.CandidateSkillResponse;
import com.backend.itjob.profile.enums.SuccessCode;
import com.backend.itjob.profile.service.CandidateSkillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profile/candidates/me/skills")
@RequiredArgsConstructor
public class CandidateSkillController {

    private final CandidateSkillService candidateSkillService;

    @PostMapping
    public ResponseEntity<ApiResponse<CandidateSkillResponse>> create(
            @AuthenticationPrincipal String userIdHeader,
            @RequestBody @Valid CandidateSkillCreateRequest request)
    {
        Long userId = Long.valueOf(userIdHeader);
        CandidateSkillResponse response = candidateSkillService.create(userId, request);

        return ResponseEntity
                .status(SuccessCode.CANDIDATE_SKILL_CREATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.CANDIDATE_SKILL_CREATED.getCode(),
                        SuccessCode.CANDIDATE_SKILL_CREATED.getMessage(),
                        response
                ));
    }

    @PutMapping("/{candidateSkillId}")
    public ResponseEntity<ApiResponse<CandidateSkillResponse>> update(
            @AuthenticationPrincipal String userIdHeader,
            @PathVariable("candidateSkillId") Long candidateSkillId,
            @RequestBody CandidateSkillUpdateRequest request)
    {
        Long userId = Long.valueOf(userIdHeader);
        CandidateSkillResponse response = candidateSkillService.update(userId, candidateSkillId, request);

        return ResponseEntity
                .status(SuccessCode.CANDIDATE_SKILL_UPDATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.CANDIDATE_SKILL_UPDATED.getCode(),
                        SuccessCode.CANDIDATE_SKILL_UPDATED.getMessage(),
                        response
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CandidateSkillResponse>>> getAll(
            @AuthenticationPrincipal String userIdHeader)
    {
        Long userId = Long.valueOf(userIdHeader);
        List<CandidateSkillResponse> skills = candidateSkillService.getAllByCandidate(userId);

        return ResponseEntity
                .status(SuccessCode.CANDIDATE_SKILL_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.CANDIDATE_SKILL_FETCHED.getCode(),
                        SuccessCode.CANDIDATE_SKILL_FETCHED.getMessage(),
                        skills
                ));
    }

    @DeleteMapping("/{candidateSkillId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal String userIdHeader,
            @PathVariable("candidateSkillId") Long candidateSkillId)
    {
        Long userId = Long.valueOf(userIdHeader);
        candidateSkillService.delete(userId, candidateSkillId);

        return ResponseEntity
                .status(SuccessCode.CANDIDATE_SKILL_DELETED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.CANDIDATE_SKILL_DELETED.getCode(),
                        SuccessCode.CANDIDATE_SKILL_DELETED.getMessage(),
                        null
                ));
    }
}
