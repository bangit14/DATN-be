package com.backend.itjob.profile.controller;

import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.common.storage.S3FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/profile/internal")
@RequiredArgsConstructor
public class InternalController {

    private final S3FileStorageService s3FileStorageService;

    @PostMapping("/companies/logo-upload")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<String>> uploadCompanyLogo(
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Company logo file is required");
        }
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("Company logo must be an image");
        }

        String logoUrl = s3FileStorageService.storeFile(file);
        return ResponseEntity.ok(ApiResponse.success(
                "COMPANY_LOGO_UPLOADED",
                "Company logo uploaded successfully",
                logoUrl
        ));
    }
}
