package com.backend.itjob.matching.service;

import com.backend.itjob.matching.dto.JobMatchResult;
import com.backend.itjob.matching.dto.JobMatchingRequest;

import java.util.List;

public interface MatchingService {

    /**
     * Find matching jobs for a user's CV
     *
     * @param userId  user id from X-User-Id header
     * @param request matching request (cvId, desired location, filters)
     * @return ranked list of matching jobs
     */
    List<JobMatchResult> matchJobs(Long userId, JobMatchingRequest request);
}
