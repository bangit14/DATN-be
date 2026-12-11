package com.backend.itjob.matching.controller;

import com.backend.itjob.matching.dto.JobMatchResult;
import com.backend.itjob.matching.dto.JobMatchingRequest;
import com.backend.itjob.matching.service.MatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matching/v1")
@RequiredArgsConstructor
public class MatchingClientController {

    private final MatchingService matchingService;

    /**
     * Client API:
     * - Auth: required (X-User-Id handled by JwtHeaderAuthenticationFilter (principal = user id as String))
     * - Body: cvId + desired location
     * - Response: list of matched job IDs
     */
    @PostMapping("/find-my-jobs")
    @PreAuthorize("hasRole('CANDIDATE')")
    public List<JobMatchResult> findMyJobs(
            @AuthenticationPrincipal String userId,
            @RequestBody JobMatchingRequest request
    ) {
        return matchingService.matchJobs(Long.valueOf(userId), request);
    }
}
