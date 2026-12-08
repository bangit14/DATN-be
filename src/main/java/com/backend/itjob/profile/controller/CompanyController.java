package com.backend.itjob.profile.controller;

import com.backend.itjob.profile.dto.request.CompanyRequest;
import com.backend.itjob.profile.dto.request.CompanyUpdateRequest;
import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.profile.dto.response.CompanyResponse;
import com.backend.itjob.profile.enums.SuccessCode;
import com.backend.itjob.profile.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompany(
            @AuthenticationPrincipal String userIdHeader
    ) {
        UUID userId = UUID.fromString(userIdHeader);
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
            @PathVariable("companyId") UUID companyId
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
        UUID userId = UUID.fromString(userIdHeader);
        CompanyResponse response = companyService.updateByUser(userId, request);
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
