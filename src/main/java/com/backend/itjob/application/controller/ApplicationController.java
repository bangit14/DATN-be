package com.backend.itjob.application.controller;

import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.application.dto.request.ApplyRequest;
import com.backend.itjob.application.dto.request.UpdateApplicationStatusRequest;
import com.backend.itjob.application.dto.response.ApplicationResponse;
import com.backend.itjob.application.enums.ApplicationStatus;
import com.backend.itjob.application.enums.SuccessCode;
import com.backend.itjob.application.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.backend.itjob.application.dto.response.EmployerDashboardStatsDto;

import java.util.List;

@RestController
@RequestMapping("/api/applying/v1")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/stats")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<EmployerDashboardStatsDto>> getDashboardStats(
            @RequestBody List<Long> jobIds,
            @AuthenticationPrincipal String employerIdStr
    ) {
        EmployerDashboardStatsDto stats = applicationService.getStatsForEmployer(Long.valueOf(employerIdStr), jobIds);

        return ResponseEntity.ok(ApiResponse.success(
                "STATS_FETCHED",
                "Lấy thống kê dashboard thành công",
                stats
        ));
    }

    // Used by candidate-service before deleting a CV; scoped to the caller's own applications.
    @GetMapping("/cv-in-use/{cvId}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public boolean isCvInUse(@PathVariable("cvId") Long cvId, @AuthenticationPrincipal String candidateUserIdStr) {
        return applicationService.isCvInUse(Long.valueOf(candidateUserIdStr), cvId);
    }

    // 1. Sinh viên / Ứng viên nộp đơn
    @PostMapping("/apply")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<ApplicationResponse>> applyJob(
            @RequestBody ApplyRequest request,
            @AuthenticationPrincipal String candidateUserIdStr) {

        Long candidateUserId = Long.valueOf(candidateUserIdStr);
        ApplicationResponse response = applicationService.applyJob(candidateUserId, request);

        return ResponseEntity
                .status(SuccessCode.APPLICATION_SUBMITTED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.APPLICATION_SUBMITTED.getCode(),
                        SuccessCode.APPLICATION_SUBMITTED.getMessage(),
                        response
                ));
    }

    // 2. Sinh viên / Ứng viên xem lịch sử nộp đơn
    @GetMapping({"/candidate/my-applications", "/my-applications"})
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<List<ApplicationResponse>>> getMyApplications(
            @AuthenticationPrincipal String candidateUserIdStr) {

        Long candidateUserId = Long.valueOf(candidateUserIdStr);
        List<ApplicationResponse> response = applicationService.getMyApplications(candidateUserId);

        return ResponseEntity
                .status(SuccessCode.APPLICATION_LIST_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.APPLICATION_LIST_FETCHED.getCode(),
                        SuccessCode.APPLICATION_LIST_FETCHED.getMessage(),
                        response
                ));
    }

    // 3. Nhà tuyển dụng xem chi tiết đơn
    @GetMapping("/employer/applications/{id}")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<ApplicationResponse>> getApplicationDetail(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal String employerIdStr) {

        Long employerId = Long.valueOf(employerIdStr);
        ApplicationResponse response = applicationService.getApplicationDetailForEmployer(employerId, id);

        return ResponseEntity
                .status(SuccessCode.APPLICATION_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.APPLICATION_FETCHED.getCode(),
                        SuccessCode.APPLICATION_FETCHED.getMessage(),
                        response
                ));
    }

    @GetMapping("/employer/posts/{postId}/applications")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<Page<ApplicationResponse>>> getCandidatesByPost(
            @PathVariable("postId") Long postId,

            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            // -----------------

            @AuthenticationPrincipal String employerIdStr) {

        Long employerId = Long.valueOf(employerIdStr);

        Page<ApplicationResponse> response = applicationService.getApplicationsByPostId(employerId, postId, page, size);

        return ResponseEntity.ok(ApiResponse.success(
                SuccessCode.APPLICATION_LIST_FETCHED.getCode(),
                "Get candidate list successfully",
                response
        ));
    }

    // Tất cả đơn ứng tuyển vào các tin của nhà tuyển dụng (lọc status tuỳ chọn)
    @GetMapping("/employer/applications")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<Page<ApplicationResponse>>> getEmployerApplications(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "status", required = false) ApplicationStatus status,
            @AuthenticationPrincipal String employerIdStr) {

        Page<ApplicationResponse> response = applicationService.getEmployerApplications(
                Long.valueOf(employerIdStr), status, page, Math.min(size, 500));

        return ResponseEntity.ok(ApiResponse.success(
                SuccessCode.APPLICATION_LIST_FETCHED.getCode(),
                SuccessCode.APPLICATION_LIST_FETCHED.getMessage(),
                response
        ));
    }

    // 4. Nhà tuyển dụng cập nhật trạng thái đơn (Duyệt / Từ chối)
    @PatchMapping("/employer/applications/{id}/status")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<Void>> updateStatus(
            @PathVariable("id") Long applicationId,
            @RequestBody UpdateApplicationStatusRequest request,
            @AuthenticationPrincipal String employerIdStr) {

        Long employerId = Long.valueOf(employerIdStr);

        applicationService.updateApplicationStatus(
                employerId,
                applicationId,
                request.getStatus(),
                request.getNote()
        );

        return ResponseEntity.ok(ApiResponse.success(
                "APP_UPDATED",
                "Application status updated to " + request.getStatus(),
                null
        ));
    }
}