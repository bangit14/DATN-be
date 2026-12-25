package com.backend.itjob.job.controller;

import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.dto.request.JobPostRequest;
import com.backend.itjob.job.dto.request.JobPostFieldFilter;
import com.backend.itjob.job.dto.request.JobPostPageRequest;
import com.backend.itjob.job.dto.response.ListDataRes;
import com.backend.itjob.job.dto.request.JobPostUpdateRequest;
import com.backend.itjob.common.dto.ApiResponse;
import com.backend.itjob.job.dto.response.JobFilterOptionsResponse;
import com.backend.itjob.job.dto.response.JobPostResponse;
import com.backend.itjob.job.dto.response.JobPostSummaryResponse;
import com.backend.itjob.job.enums.SuccessCode;
import com.backend.itjob.job.service.JdIndexer;
import com.backend.itjob.job.service.JobPostService;
import com.backend.itjob.job.dto.response.JdDraftResponse;
import com.backend.itjob.job.enums.ErrorCode;
import com.backend.itjob.job.exception.AppException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/job-posts", "/api/jobs", "/api/internship-post"})
@RequiredArgsConstructor
@Slf4j
public class JobPostController {

    private final JobPostService jobPostService;
    private final JdIndexer jdIndexer;

    @PostMapping("/create")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<JobPostResponse>> createPost(
            @AuthenticationPrincipal String employerId,
            @RequestBody JobPostRequest request) {
        Long employerUUID = Long.valueOf(employerId);
        JobPostResponse response = jobPostService.createPost(employerUUID, request);
        log.info("Created job post by employerId={}, postId={}", employerUUID, response.getId());

        return ResponseEntity
                .status(SuccessCode.POST_CREATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.POST_CREATED.getCode(),
                        SuccessCode.POST_CREATED.getMessage(),
                        response
                ));
    }

    /** Employer uploads a JD file (pdf/docx/txt): the AI indexes it now, the form gets the fields read from it. */
    @PostMapping(value = "/employer/jd-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<JdDraftResponse>> readJdFile(@RequestPart("file") MultipartFile file) {
        String name = StringUtils.defaultString(file.getOriginalFilename()).toLowerCase();
        if (file.isEmpty() || !(name.endsWith(".pdf") || name.endsWith(".docx") || name.endsWith(".txt"))) {
            throw new AppException(ErrorCode.INVALID_JD_FILE);
        }
        return ResponseEntity.ok(ApiResponse.success("JOB_200", "JD file read", jdIndexer.draft(file)));
    }

    @PutMapping("/update")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<JobPostResponse>> updatePost(
            @AuthenticationPrincipal String employerId,
            @RequestParam("postId") Long postId,
            @RequestBody JobPostUpdateRequest request) {
        Long employerUUID = Long.valueOf(employerId);
        JobPostResponse response = jobPostService.updatePost(employerUUID, postId, request);
        log.info("Updated job post postId={} by employerId={}", postId, employerUUID);

        return ResponseEntity
                .status(SuccessCode.POST_UPDATED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.POST_UPDATED.getCode(),
                        SuccessCode.POST_UPDATED.getMessage(),
                        response
                ));
    }

    @GetMapping("/rejected-hidden")
    @PreAuthorize("hasRole('ADMIN')") // every company's hidden/rejected posts: admin page only
    public ResponseEntity<ApiResponse<List<JobPostSummaryResponse>>> getRejectedAndHidden() {
        List<JobPostSummaryResponse> result = jobPostService.getRejectedAndHiddenPosts();
        return ResponseEntity
                .status(SuccessCode.INTERNSHIP_POST_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.INTERNSHIP_POST_FETCHED.getCode(),
                        SuccessCode.INTERNSHIP_POST_FETCHED.getMessage(),
                        result
                ));
    }

    @PatchMapping("/hide")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> hidePost(
            @AuthenticationPrincipal String employerId,
            @RequestParam("postId") Long postId) {
        Long employerUUID = Long.valueOf(employerId);
        jobPostService.hidePost(employerUUID, postId);
        log.info("Hidden job post postId={} by employerId={}", postId, employerUUID);

        return ResponseEntity
                .status(SuccessCode.POST_HIDDEN.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.POST_HIDDEN.getCode(),
                        SuccessCode.POST_HIDDEN.getMessage(),
                        null
                ));
    }

    @GetMapping("/admin/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<JobPostSummaryResponse>>> getPendingPosts() {
        List<JobPostSummaryResponse> result = jobPostService.getPendingPosts();
        return ResponseEntity
                .status(SuccessCode.INTERNSHIP_POST_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.INTERNSHIP_POST_FETCHED.getCode(),
                        SuccessCode.INTERNSHIP_POST_FETCHED.getMessage(),
                        result
                ));
    }

    @GetMapping("/admin/detail")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<JobPostResponse>> getPostDetailForAdmin(
            @RequestParam("postId") Long postId) {

        JobPostResponse response = jobPostService.getPostDetailForAdmin(postId);

        return ResponseEntity
                .status(SuccessCode.INTERNSHIP_POST_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.INTERNSHIP_POST_FETCHED.getCode(),
                        SuccessCode.INTERNSHIP_POST_FETCHED.getMessage(),
                        response
                ));
    }

    @PatchMapping("/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<JobPostResponse>> approvePost(
            @AuthenticationPrincipal String adminId,
            @RequestParam("postId") Long postId) {
        Long adminUUID = Long.valueOf(adminId);
        JobPostResponse response = jobPostService.approvePost(postId, adminUUID);
        log.info("Admin {} approved post {}", adminUUID, postId);

        return ResponseEntity
                .status(SuccessCode.POST_APPROVED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.POST_APPROVED.getCode(),
                        SuccessCode.POST_APPROVED.getMessage(),
                        response
                ));
    }

    @PatchMapping("/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> rejectPost(
            @AuthenticationPrincipal String adminId,
            @RequestParam("postId") Long postId,
            @RequestBody @jakarta.validation.Valid com.backend.itjob.job.dto.request.RemovePostRequest request) {
        jobPostService.rejectPost(postId, request.reason());
        log.info("Admin {} took down post {}", adminId, postId);

        return ResponseEntity
                .status(SuccessCode.POST_HIDDEN.getStatus())
                .body(ApiResponse.success(
                        "POST_REJECTED",
                        "Đã gỡ tin tuyển dụng",
                        null
                ));
    }

    @GetMapping("/detail")
    public ResponseEntity<ApiResponse<JobPostResponse>> getPostDetail(
            @RequestParam("postId") Long postId) {
        JobPostResponse response = jobPostService.getPostDetail(postId);

        return ResponseEntity
                .status(SuccessCode.INTERNSHIP_POST_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.INTERNSHIP_POST_FETCHED.getCode(),
                        SuccessCode.INTERNSHIP_POST_FETCHED.getMessage(),
                        response
                ));
    }

    @GetMapping("/employer/detail")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<JobPostResponse>> getEmployerPostDetail(
            @AuthenticationPrincipal String employerId,
            @RequestParam("postId") Long postId
    ) {
        Long empId = Long.valueOf(employerId);
        JobPostResponse response = jobPostService.getEmployerPostDetail(empId, postId);

        return ResponseEntity.ok(ApiResponse.success(
                SuccessCode.INTERNSHIP_POST_FETCHED.getCode(),
                SuccessCode.INTERNSHIP_POST_FETCHED.getMessage(),
                response
        ));
    }

    @PostMapping({"/getJobPostPage", "/filter", "/search"})
    public ResponseEntity<ApiResponse<ListDataRes<JobPostSummaryResponse>>> getJobPostPage(
            @RequestBody(required = false) JobPostPageRequest request
    ) {
        if (request == null) {
            request = new JobPostPageRequest();
        }
        ListDataRes<JobPostSummaryResponse> result = jobPostService.getJobPostPage(request);
        return ResponseEntity
                .status(SuccessCode.INTERNSHIP_POST_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.INTERNSHIP_POST_FETCHED.getCode(),
                        SuccessCode.INTERNSHIP_POST_FETCHED.getMessage(),
                        result
                ));
    }



    @GetMapping("/filter-options")
    public ResponseEntity<ApiResponse<JobFilterOptionsResponse>> getFilterOptions() {
        JobFilterOptionsResponse options = jobPostService.getFilterOptions();
        return ResponseEntity.ok(ApiResponse.success(
                SuccessCode.GET_SUCCESS.getCode(),
                "Job filter options fetched successfully",
                options
        ));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<JobPostSummaryResponse>>> searchPosts(
            @RequestParam(value = "keyword", required = false, defaultValue = "") String keyword,
            @RequestParam(value = "workMode", required = false) String workMode,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "skillId", required = false) Long skillId,
            @RequestParam(value = "companyId", required = false) Long companyId,
            @RequestParam(value = "level", required = false) String level,
            @RequestParam(value = "minSalary", required = false) Long minSalary,
            @RequestParam(value = "maxSalary", required = false) Long maxSalary,
            @RequestParam(value = "salaryNegotiable", required = false) Boolean salaryNegotiable,
            @RequestParam(value = "industry", required = false) String industry,
            @RequestParam(value = "industryId", required = false) Long industryId,
            @PageableDefault(size = 10)
            @SortDefault.SortDefaults({
                    @SortDefault(sort = "expiredAt", direction = Sort.Direction.ASC),
                    @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC)
            }) Pageable pageable
    ) {

        Page<JobPostSummaryResponse> result = jobPostService.searchPosts(
                keyword,
                workMode,
                skillId,
                companyId,
                location,
                level,
                minSalary,
                maxSalary,
                salaryNegotiable,
                industry,
                industryId,
                pageable
        );

        return ResponseEntity
                .status(SuccessCode.INTERNSHIP_POST_FETCHED.getStatus())
                .body(ApiResponse.success(
                        SuccessCode.INTERNSHIP_POST_FETCHED.getCode(),
                        SuccessCode.INTERNSHIP_POST_FETCHED.getMessage(),
                        result
                ));
    }

    /** GET lists; POST also takes advanced filters in the body. */
    @RequestMapping(value = "/employer/my-posts", method = {RequestMethod.GET, RequestMethod.POST})
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<Page<JobPostResponse>>> getMyPosts(
            @AuthenticationPrincipal String userIdStr,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "status", required = false) PostStatus status,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestBody(required = false) List<List<JobPostFieldFilter>> filters
    ) {
        Long employerId = Long.valueOf(userIdStr);

        Page<JobPostResponse> response = jobPostService.getMyPosts(employerId, status, keyword, filters, page, size);

        return ResponseEntity.ok(ApiResponse.success(
                SuccessCode.INTERNSHIP_POST_FETCHED.getCode(),
                "Get my posts successfully",
                response
        ));
    }

    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAdminStats() {
        Map<String, Object> stats = jobPostService.getAdminStats();
        return ResponseEntity.ok(ApiResponse.success(
                SuccessCode.INTERNSHIP_POST_FETCHED.getCode(),
                "Get admin stats successfully",
                stats
        ));
    }
}
