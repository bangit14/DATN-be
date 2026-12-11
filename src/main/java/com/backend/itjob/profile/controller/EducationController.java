package com.backend.itjob.profile.controller;

import com.backend.itjob.profile.dto.request.candidate.education.EducationCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.education.EducationUpdateRequest;
import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.profile.dto.response.candidate.education.EducationResponse;
import com.backend.itjob.profile.enums.SuccessCode;
import com.backend.itjob.profile.service.EducationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profile/candidates/me/educations")
@RequiredArgsConstructor
public class EducationController {

    private final EducationService educationService;

    @PostMapping
    public ResponseEntity<ApiResponse<EducationResponse>> create(
            @AuthenticationPrincipal String userIdHeader,
            @RequestBody EducationCreateRequest request)
    {
        Long userId = Long.valueOf(userIdHeader);
        EducationResponse response = educationService.create(userId, request);

        return ResponseEntity
                .status(SuccessCode.EDUCATION_CREATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.EDUCATION_CREATED.getCode(),
                        SuccessCode.EDUCATION_CREATED.getMessage(),
                        response
                ));
    }

    @PutMapping("/{educationId}")
    public ResponseEntity<ApiResponse<EducationResponse>> update(
            @AuthenticationPrincipal String userIdHeader,
            @PathVariable("educationId") Long educationId,
            @RequestBody EducationUpdateRequest request)
    {
        Long userId = Long.valueOf(userIdHeader);
        EducationResponse response = educationService.update(userId, educationId, request);

        return ResponseEntity
                .status(SuccessCode.EDUCATION_UPDATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.EDUCATION_UPDATED.getCode(),
                        SuccessCode.EDUCATION_UPDATED.getMessage(),
                        response
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EducationResponse>>> getAll(
            @AuthenticationPrincipal String userIdHeader)
    {
        Long userId = Long.valueOf(userIdHeader);
        List<EducationResponse> educations = educationService.getAllByCandidate(userId);

        return ResponseEntity
                .status(SuccessCode.EDUCATION_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.EDUCATION_FETCHED.getCode(),
                        SuccessCode.EDUCATION_FETCHED.getMessage(),
                        educations
                ));
    }

    @DeleteMapping("/{educationId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal String userIdHeader,
            @PathVariable("educationId") Long educationId)
    {
        Long userId = Long.valueOf(userIdHeader);
        educationService.delete(userId, educationId);

        return ResponseEntity
                .status(SuccessCode.EDUCATION_DELETED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.EDUCATION_DELETED.getCode(),
                        SuccessCode.EDUCATION_DELETED.getMessage(),
                        null
                ));
    }
}
