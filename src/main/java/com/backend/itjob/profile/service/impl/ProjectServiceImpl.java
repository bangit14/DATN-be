package com.backend.itjob.profile.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.itjob.profile.dto.request.candidate.project.ProjectCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.project.ProjectUpdateRequest;
import com.backend.itjob.profile.dto.response.candidate.project.ProjectResponse;
import com.backend.itjob.profile.entity.Candidate;
import com.backend.itjob.profile.entity.Project;
import com.backend.itjob.profile.enums.ErrorCode;
import com.backend.itjob.profile.exception.AppException;
import com.backend.itjob.profile.mapper.ProjectMapper;
import com.backend.itjob.profile.mapper.db.CandidateDbMapper;
import com.backend.itjob.profile.service.ProjectService;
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
public class ProjectServiceImpl implements ProjectService {

    private final ProjectMapper projectMapper;
    private final CandidateDbMapper candidateDbMapper;

    @Override
    @PreAuthorize("isAuthenticated()")
    public ProjectResponse create(Long userId, ProjectCreateRequest request) {
        Candidate candidate = findCandidateOrThrow(userId);
        List<Project> projects = mutableProjects(candidate);

        long nextId = projects.stream()
                .map(Project::getId)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L) + 1L;

        Project project = projectMapper.toEntity(request);
        project.setId(nextId);
        project.setCandidateId(candidate.getId());
        Instant now = Instant.now();
        project.setCreatedAt(now);
        project.setUpdatedAt(now);

        projects.add(project);
        candidate.setProjects(projects);
        candidate.setUpdatedAt(now);
        candidateDbMapper.updateById(candidate);

        return projectMapper.toResponse(project);
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    public ProjectResponse update(Long userId, Long projectId, ProjectUpdateRequest request) {
        Candidate candidate = findCandidateOrThrow(userId);
        List<Project> projects = mutableProjects(candidate);

        Project project = projects.stream()
                .filter(p -> Objects.equals(p.getId(), projectId))
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.PROJECT_NOT_FOUND));

        projectMapper.updateEntity(project, request);
        Instant now = Instant.now();
        project.setUpdatedAt(now);
        candidate.setProjects(projects);
        candidate.setUpdatedAt(now);
        candidateDbMapper.updateById(candidate);

        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("isAuthenticated()")
    public List<ProjectResponse> getAllByCandidate(Long userId) {
        Candidate candidate = candidateDbMapper.selectOne(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getUserId, userId)
        );
        if (candidate == null || candidate.getProjects() == null) {
            return List.of();
        }
        return candidate.getProjects().stream()
                .map(projectMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    public void delete(Long userId, Long projectId) {
        Candidate candidate = findCandidateOrThrow(userId);
        List<Project> projects = mutableProjects(candidate);

        boolean removed = projects.removeIf(p -> Objects.equals(p.getId(), projectId));
        if (!removed) {
            throw new AppException(ErrorCode.PROJECT_NOT_FOUND);
        }

        candidate.setProjects(projects);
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

    private List<Project> mutableProjects(Candidate candidate) {
        return candidate.getProjects() != null ? new ArrayList<>(candidate.getProjects()) : new ArrayList<>();
    }
}
