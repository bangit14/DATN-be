package com.backend.itjob.profile.controller;

import com.backend.itjob.profile.dto.request.candidate.project.ProjectCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.project.ProjectUpdateRequest;
import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.profile.dto.response.candidate.project.ProjectResponse;
import com.backend.itjob.profile.enums.SuccessCode;
import com.backend.itjob.profile.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profile/candidates/me/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectResponse>> create(
            @AuthenticationPrincipal String userIdHeader,
            @RequestBody ProjectCreateRequest request)
    {
        Long userId = Long.valueOf(userIdHeader);
        ProjectResponse response = projectService.create(userId, request);

        return ResponseEntity
                .status(SuccessCode.PROJECT_CREATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.PROJECT_CREATED.getCode(),
                        SuccessCode.PROJECT_CREATED.getMessage(),
                        response
                ));
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ApiResponse<ProjectResponse>> update(
            @AuthenticationPrincipal String userIdHeader,
            @PathVariable("projectId") Long projectId,
            @RequestBody ProjectUpdateRequest request)
    {
        Long userId = Long.valueOf(userIdHeader);
        ProjectResponse response = projectService.update(userId, projectId, request);

        return ResponseEntity
                .status(SuccessCode.PROJECT_UPDATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.PROJECT_UPDATED.getCode(),
                        SuccessCode.PROJECT_UPDATED.getMessage(),
                        response
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProjectResponse>>> getAll(
            @AuthenticationPrincipal String userIdHeader)
    {
        Long userId = Long.valueOf(userIdHeader);
        List<ProjectResponse> projects = projectService.getAllByCandidate(userId);

        return ResponseEntity
                .status(SuccessCode.PROJECT_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.PROJECT_FETCHED.getCode(),
                        SuccessCode.PROJECT_FETCHED.getMessage(),
                        projects
                ));
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal String userIdHeader,
            @PathVariable("projectId") Long projectId)
    {
        Long userId = Long.valueOf(userIdHeader);
        projectService.delete(userId, projectId);

        return ResponseEntity
                .status(SuccessCode.PROJECT_DELETED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.PROJECT_DELETED.getCode(),
                        SuccessCode.PROJECT_DELETED.getMessage(),
                        null
                ));
    }
}
