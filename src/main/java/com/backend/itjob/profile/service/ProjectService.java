package com.backend.itjob.profile.service;

import com.backend.itjob.profile.dto.request.candidate.project.ProjectCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.project.ProjectUpdateRequest;
import com.backend.itjob.profile.dto.response.candidate.project.ProjectResponse;

import java.util.List;
import java.util.UUID;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.profile.entity.Project;

public interface ProjectService extends IService<Project> {
    ProjectResponse create(UUID userId, ProjectCreateRequest request);

    ProjectResponse update(UUID userId, UUID projectId, ProjectUpdateRequest request);

    void delete(UUID userId, UUID projectId);

    List<ProjectResponse> getAllByCandidate(UUID userId);
}
