package com.backend.itjob.profile.service;

import com.backend.itjob.profile.dto.request.candidate.project.ProjectCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.project.ProjectUpdateRequest;
import com.backend.itjob.profile.dto.response.candidate.project.ProjectResponse;

import java.util.List;

public interface ProjectService {
    ProjectResponse create(Long userId, ProjectCreateRequest request);

    ProjectResponse update(Long userId, Long projectId, ProjectUpdateRequest request);

    void delete(Long userId, Long projectId);

    List<ProjectResponse> getAllByCandidate(Long userId);
}
