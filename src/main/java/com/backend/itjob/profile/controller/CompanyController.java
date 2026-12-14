package com.backend.itjob.profile.controller;

import com.backend.itjob.profile.dto.request.CompanyRequest;
import com.backend.itjob.profile.dto.request.CompanyUpdateRequest;
import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.common.storage.S3FileStorageService;
import com.backend.itjob.profile.dto.response.CompanyResponse;
import com.backend.itjob.profile.enums.SuccessCode;
import com.backend.itjob.profile.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.List;

@RestController
@RequestMapping("/api/profile/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;
    private final S3FileStorageService s3FileStorageService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompany(
            @AuthenticationPrincipal String userIdHeader
    ) {
        Long userId = Long.valueOf(userIdHeader);
        CompanyResponse response = companyService.getByUserId(userId);
        return ResponseEntity
                .status(SuccessCode.COMPANY_INFO_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.COMPANY_INFO_FETCHED.getCode(),
                        SuccessCode.COMPANY_INFO_FETCHED.getMessage(),
                        response
                ));
    }

    // Lấy chi tiết công ty theo companyId (cho mọi user đã đăng nhập)
    @GetMapping("/{companyId}")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompanyById(
            @PathVariable("companyId") Long companyId
    ) {
        CompanyResponse response = companyService.getById(companyId);

        return ResponseEntity
                .status(SuccessCode.COMPANY_INFO_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.COMPANY_INFO_FETCHED.getCode(),
                        SuccessCode.COMPANY_INFO_FETCHED.getMessage(),
                        response
                ));
    }

    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<CompanyResponse>> updateCompany(
            @AuthenticationPrincipal String userIdHeader,
            @RequestBody CompanyUpdateRequest request
    ) {
        Long userId = Long.valueOf(userIdHeader);
        CompanyResponse response = companyService.updateByUser(userId, request);
        return ResponseEntity
                .status(SuccessCode.COMPANY_INFO_UPDATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.COMPANY_INFO_UPDATED.getCode(),
                        SuccessCode.COMPANY_INFO_UPDATED.getMessage(),
                        response
                ));
    }

    // Employer tự tải logo cho công ty của mình (ảnh, tối đa 5 MB — kiểm tra trong storage)
    @PostMapping("/upload-logo")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<CompanyResponse>> uploadLogo(
            @AuthenticationPrincipal String userIdHeader,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        if (file == null || file.isEmpty() || file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("Company logo must be an image");
        }
        String logoKey = s3FileStorageService.storeAvatarKey(file);
        CompanyResponse response = companyService.updateByUser(Long.valueOf(userIdHeader),
                CompanyUpdateRequest.builder().logoUrl(logoKey).build());
        return ResponseEntity
                .status(SuccessCode.COMPANY_INFO_UPDATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.COMPANY_INFO_UPDATED.getCode(),
                        SuccessCode.COMPANY_INFO_UPDATED.getMessage(),
                        response
                ));
    }

    // Lấy danh sách tất cả công ty (dành cho admin / debug)
    @GetMapping()
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getAllCompanies() {
        List<CompanyResponse> responses = companyService.getAll();
        return ResponseEntity
                .status(SuccessCode.COMPANIES_LIST_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.COMPANIES_LIST_FETCHED.getCode(),
                        SuccessCode.COMPANIES_LIST_FETCHED.getMessage(),
                        responses
                ));
    }
}
