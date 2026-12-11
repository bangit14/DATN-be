package com.backend.itjob.profile.controller;

import com.backend.itjob.profile.dto.request.candidate.social.SocialLinkCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.social.SocialLinkUpdateRequest;
import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.profile.dto.response.candidate.social.SocialLinkResponse;
import com.backend.itjob.profile.enums.SuccessCode;
import com.backend.itjob.profile.service.SocialLinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profile/candidates/me/social-links")
@RequiredArgsConstructor
public class SocialLinkController {

    private final SocialLinkService socialLinkService;

    @PostMapping
    public ResponseEntity<ApiResponse<SocialLinkResponse>> create(
            @AuthenticationPrincipal String userIdHeader,
            @RequestBody @Valid SocialLinkCreateRequest request)
    {
        Long userId = Long.valueOf(userIdHeader);
        SocialLinkResponse response = socialLinkService.create(userId, request);

        return ResponseEntity
                .status(SuccessCode.SOCIAL_LINK_CREATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.SOCIAL_LINK_CREATED.getCode(),
                        SuccessCode.SOCIAL_LINK_CREATED.getMessage(),
                        response
                ));
    }

    @PutMapping("/{socialLinkId}")
    public ResponseEntity<ApiResponse<SocialLinkResponse>> update(
            @AuthenticationPrincipal String userIdHeader,
            @PathVariable("socialLinkId") Long socialLinkId,
            @RequestBody SocialLinkUpdateRequest request)
    {
        Long userId = Long.valueOf(userIdHeader);
        SocialLinkResponse response = socialLinkService.update(userId, socialLinkId, request);

        return ResponseEntity
                .status(SuccessCode.SOCIAL_LINK_UPDATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.SOCIAL_LINK_UPDATED.getCode(),
                        SuccessCode.SOCIAL_LINK_UPDATED.getMessage(),
                        response
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SocialLinkResponse>>> getAll(
            @AuthenticationPrincipal String userIdHeader)
    {
        Long userId = Long.valueOf(userIdHeader);
        List<SocialLinkResponse> links = socialLinkService.getAllByCandidate(userId);

        return ResponseEntity
                .status(SuccessCode.SOCIAL_LINK_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.SOCIAL_LINK_FETCHED.getCode(),
                        SuccessCode.SOCIAL_LINK_FETCHED.getMessage(),
                        links
                ));
    }

    @DeleteMapping("/{socialLinkId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal String userIdHeader,
            @PathVariable("socialLinkId") Long socialLinkId)
    {
        Long userId = Long.valueOf(userIdHeader);
        socialLinkService.delete(userId, socialLinkId);

        return ResponseEntity
                .status(SuccessCode.SOCIAL_LINK_DELETED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.SOCIAL_LINK_DELETED.getCode(),
                        SuccessCode.SOCIAL_LINK_DELETED.getMessage(),
                        null
                ));
    }
}
