package com.backend.itjob.job.service;

import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.dto.request.JobPostFieldFilter;
import com.backend.itjob.job.dto.request.JobPostPageRequest;
import com.backend.itjob.job.dto.request.JobPostRequest;
import com.backend.itjob.job.dto.request.JobPostUpdateRequest;
import com.backend.itjob.job.dto.response.JobFilterOptionsResponse;
import com.backend.itjob.job.dto.response.JobPostResponse;
import com.backend.itjob.job.dto.response.JobPostSummaryResponse;
import com.backend.itjob.job.dto.response.ListDataRes;
import com.backend.itjob.job.entity.JobPost;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface JobPostService extends IService<JobPost> {

    JobPostResponse createPost(Long employerUserId, JobPostRequest request);

    JobPostResponse updatePost(Long employerUserId, Long postId, JobPostUpdateRequest request);

    void hidePost(Long employerUserId, Long postId);

    JobPostResponse getPostDetail(Long postId);

    ListDataRes<JobPostSummaryResponse> getJobPostPage(JobPostPageRequest request);

    Page<JobPostSummaryResponse> searchPosts(String keyword, String workMode, Long skillId, Long companyId, String location, String level, Pageable pageable);

    default Page<JobPostSummaryResponse> searchPosts(
            String keyword, String workMode, Long skillId, Long companyId,
            String location, String level,
            Long minSalary, Long maxSalary, Boolean salaryNegotiable, String industry, Long industryId,
            Pageable pageable
    ) {
        return searchPosts(keyword, workMode, skillId, companyId, location, level, pageable);
    }

    default JobFilterOptionsResponse getFilterOptions() {
        return JobFilterOptionsResponse.builder().build();
    }

    JobPostResponse approvePost(Long postId, Long adminId);

    /** Admin takes a post down (REJECTED) with a reason; only an admin can put it back (approvePost). */
    void rejectPost(Long postId, String reason);

    List<JobPostSummaryResponse> getPendingPosts();

    /** filters: OR groups of AND conditions, may be null. */
    Page<JobPostResponse> getMyPosts(Long employerUserId, PostStatus status, String keyword,
                                     List<List<JobPostFieldFilter>> filters, int page, int size);

    JobPostResponse getEmployerPostDetail(Long employerUserId, Long postId);

    JobPostResponse getPostDetailForAdmin(Long id);

    List<JobPostSummaryResponse> getRejectedAndHiddenPosts();

    Map<String, Object> getAdminStats();
}
