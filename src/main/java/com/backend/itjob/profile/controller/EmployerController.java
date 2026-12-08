package com.backend.itjob.profile.controller;

import com.backend.itjob.profile.dto.request.EmployerUpdateRequest;
import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.profile.dto.response.EmployerResponse;
import com.backend.itjob.profile.enums.SuccessCode;
import com.backend.itjob.profile.service.EmployerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile/employers")
@RequiredArgsConstructor
public class EmployerController {

    private final EmployerService employerService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<EmployerResponse>> getMyProfile(
            @AuthenticationPrincipal String userIdHeader
    ) {
        UUID userId = UUID.fromString(userIdHeader);
        EmployerResponse response = employerService.getByUserId(userId);

        return ResponseEntity
                .status(SuccessCode.EMPLOYER_INFO_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.EMPLOYER_INFO_FETCHED.getCode(),
                        SuccessCode.EMPLOYER_INFO_FETCHED.getMessage(),
                        response
                ));
    }

    //Public profile để mọi user đã đăng nhập xem employer khác
    @GetMapping("/{targetUserId}")
    public ResponseEntity<ApiResponse<EmployerResponse>> getEmployerPublicProfile(
            @AuthenticationPrincipal String userIdHeader,
            @PathVariable("targetUserId") UUID targetUserId
    ) {
        UUID viewerUserId = UUID.fromString(userIdHeader);
        EmployerResponse response = employerService.getPublicProfile(viewerUserId, targetUserId);

        return ResponseEntity
                .status(SuccessCode.EMPLOYER_INFO_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.EMPLOYER_INFO_FETCHED.getCode(),
                        SuccessCode.EMPLOYER_INFO_FETCHED.getMessage(),
                        response
                ));
    }

    // Update profile info (name/gender/position)
    @PatchMapping("/me/profile")
    public ResponseEntity<ApiResponse<EmployerResponse>> updateMyProfile(
            @AuthenticationPrincipal String userIdHeader,
            @RequestBody EmployerUpdateRequest request
    ) {
        UUID userId = UUID.fromString(userIdHeader);
        EmployerResponse response = employerService.updateMyProfile(userId, request);

        return ResponseEntity
                .status(SuccessCode.EMPLOYER_INFO_UPDATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.EMPLOYER_INFO_UPDATED.getCode(),
                        SuccessCode.EMPLOYER_INFO_UPDATED.getMessage(),
                        response
                ));
    }

    @GetMapping("/by-company")
    public ResponseEntity<ApiResponse<List<EmployerResponse>>> getEmployersByCompany(
            @AuthenticationPrincipal String userIdHeader,
            @RequestParam("companyId") UUID companyId
    ) {
        UUID callerUserId = UUID.fromString(userIdHeader);
        List<EmployerResponse> responses = employerService.getAllByCompany(callerUserId, companyId);

        return ResponseEntity
                .status(SuccessCode.EMPLOYERS_LIST_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.EMPLOYERS_LIST_FETCHED.getCode(),
                        SuccessCode.EMPLOYERS_LIST_FETCHED.getMessage(),
                        responses
                ));
    }
}
