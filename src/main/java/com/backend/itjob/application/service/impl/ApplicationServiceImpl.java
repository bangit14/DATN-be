package com.backend.itjob.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.itjob.common.storage.S3FileStorageService;
import com.backend.itjob.cv.dto.CvDetailDto;
import com.backend.itjob.cv.entity.CV;
import com.backend.itjob.cv.mapper.db.CVDbMapper;
import com.backend.itjob.cv.service.CvService;
import com.backend.itjob.job.dto.response.JobPostResponse;
import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.service.JobPostService;
import com.backend.itjob.profile.dto.response.candidate.CandidateResponse;
import com.backend.itjob.profile.service.CandidateService;
import com.backend.itjob.application.dto.request.ApplyRequest;
import com.backend.itjob.application.dto.response.ApplicationResponse;
import com.backend.itjob.application.dto.response.EmployerDashboardStatsDto;
import com.backend.itjob.application.entity.Application;
import com.backend.itjob.application.enums.ApplicationStatus;
import com.backend.itjob.application.enums.ErrorCode;
import com.backend.itjob.application.exception.AppException;
import com.backend.itjob.application.entity.ApplicationStatusHistory;
import com.backend.itjob.application.mapper.db.ApplicationDbMapper;
import com.backend.itjob.application.matching.ApplicationMatcher;
import com.backend.itjob.application.matching.MatchJobProducer;
import com.backend.itjob.application.mapper.db.ApplicationStatusHistoryDbMapper;
import com.backend.itjob.application.service.ApplicationService;
import com.backend.itjob.job.entity.JobPost;
import com.backend.itjob.job.mapper.db.JobPostDbMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationServiceImpl extends ServiceImpl<ApplicationDbMapper, Application> implements ApplicationService {

    /** Anti-spam for one post: one row per candidate, re-apply only after a rejection, with a cooldown and a cap. */
    public static final int MAX_APPLY_ATTEMPTS = 3;
    static final Duration REAPPLY_COOLDOWN = Duration.ofDays(7);

    private final ApplicationDbMapper applicationDbMapper;
    private final CvService cvService;
    private final CVDbMapper cvDbMapper;
    private final S3FileStorageService s3FileStorageService;
    private final JobPostService jobPostService;
    private final CandidateService candidateService;
    private final ApplicationStatusHistoryDbMapper statusHistoryMapper;
    private final JobPostDbMapper jobPostMapper;
    private final MatchJobProducer matchJobProducer;

    @Override
    public boolean isCvInUse(Long studentId, Long cvId) {
        return applicationDbMapper.exists(new LambdaQueryWrapper<Application>()
                .eq(Application::getStudentId, studentId)
                .eq(Application::getCvId, cvId)
                .ne(Application::getStatus, ApplicationStatus.WITHDRAWN));
    }

    @Override
    public EmployerDashboardStatsDto getStatsForEmployer(Long employerId, List<Long> postIds) {
        if (postIds == null || postIds.isEmpty()) {
            return new EmployerDashboardStatsDto(0, 0);
        }

        Long total = applicationDbMapper.selectCount(
                new LambdaQueryWrapper<Application>().eq(Application::getEmployerId, employerId).in(Application::getJobPostId, postIds)
        );

        Long newApps = applicationDbMapper.selectCount(
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getEmployerId, employerId)
                        .in(Application::getJobPostId, postIds)
                        .eq(Application::getStatus, ApplicationStatus.SUBMITTED)
        );

        return new EmployerDashboardStatsDto(total != null ? total : 0, newApps != null ? newApps : 0);
    }

    @Override
    @Transactional
    public ApplicationResponse applyJob(Long studentId, ApplyRequest request) {
        if (request == null || request.getJobPostId() == null || request.getCvId() == null
                || (request.getCoverLetter() != null && request.getCoverLetter().length() > 5000)) {
            throw new AppException(ErrorCode.VALIDATION_FAILED);
        }

        // 1. Check duplicate apply. Only a rejected application may be re-submitted (the (job, student)
        // pair is unique, so that row is reused), and only after the cooldown and below the attempt cap.
        Application prior = applicationDbMapper.selectOne(
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getStudentId, studentId)
                        .eq(Application::getJobPostId, request.getJobPostId())
        );
        if (prior != null) {
            if (prior.getStatus() != ApplicationStatus.REJECTED) {
                throw new AppException(ErrorCode.DUPLICATE_APPLICATION);
            }
            if (prior.getApplyCount() >= MAX_APPLY_ATTEMPTS) {
                throw new AppException(ErrorCode.REAPPLY_LIMIT_REACHED);
            }
            if (prior.getUpdatedAt() != null && prior.getUpdatedAt().plus(REAPPLY_COOLDOWN).isAfter(Instant.now())) {
                throw new AppException(ErrorCode.REAPPLY_TOO_SOON);
            }
        }

        // 2. Validate Job Post
        JobPostResponse jobData;
        try {
            jobData = jobPostService.getPostDetail(request.getJobPostId());
        } catch (Exception e) {
            throw new AppException(ErrorCode.APPLICATION_NOT_FOUND, "Job post not found");
        }
        if (jobData == null) {
            throw new AppException(ErrorCode.APPLICATION_NOT_FOUND, "Job post not found");
        }

        if (jobData.getStatus() != PostStatus.ACTIVE) {
            throw new AppException(ErrorCode.JOB_POST_NOT_ACTIVE);
        }

        // 3. Validate CV & capture immutable snapshot at apply time
        CvDetailDto cvData;
        try {
            cvData = cvService.findCvDetailById(request.getCvId(), studentId);
            if (cvData == null) throw new AppException(ErrorCode.CV_NOT_FOUND);
        } catch (Exception e) {
            log.error("Error verifying CV ownership: {}", e.getMessage());
            throw new AppException(ErrorCode.CV_NOT_FOUND, "CV not found or access denied");
        }
        CV rawCv = cvDbMapper.selectById(request.getCvId());
        String cvFileKeySnapshot = rawCv != null
                ? org.apache.commons.lang3.StringUtils.firstNonBlank(rawCv.getCvUrl(), rawCv.getPdfUrl())
                : null;
        String cvRawTextSnapshot = org.apache.commons.lang3.StringUtils.firstNonBlank(
                cvData.getRawText(), cvData.getContentJson());

        // 4. Save Application
        ApplicationStatus priorStatus = prior != null ? prior.getStatus() : null;
        Instant now = Instant.now();
        Application app = prior != null ? prior : Application.builder()
                .jobPostId(request.getJobPostId())
                .employerId(jobData.getPostedBy())
                .companyId(jobData.getCompanyId())
                .studentId(studentId)
                .build();
        app.setCompanyId(jobData.getCompanyId());
        app.setCvId(request.getCvId());
        app.setCvFileKeySnapshot(cvFileKeySnapshot);
        app.setCvRawTextSnapshot(cvRawTextSnapshot);
        app.setCoverLetter(request.getCoverLetter());
        app.setStatus(ApplicationStatus.SUBMITTED);
        app.setNote(null);
        app.setViewedAt(null);
        app.setAppliedAt(now);
        app.setUpdatedAt(now);

        if (prior != null) {
            app.setApplyCount(prior.getApplyCount() + 1);
            applicationDbMapper.updateById(app);
        } else {
            applicationDbMapper.insert(app);
            adjustApplicationCount(app.getJobPostId(), 1); // counts candidates, not attempts
        }

        statusHistoryMapper.insert(ApplicationStatusHistory.builder()
                .applicationId(app.getId())
                .fromStatus(priorStatus != null ? priorStatus.getValue() : null)
                .toStatus(ApplicationStatus.SUBMITTED.getValue())
                .changedBy(studentId)
                .note(prior != null ? "Re-applied (#" + app.getApplyCount() + ")" : "Initial submission")
                .changedAt(now)
                .build());

        // 5. Queue async CV<->JD matching; the worker runs after commit so the candidate gets an instant response
        applicationDbMapper.update(null, ApplicationMatcher.resetToPending().eq(Application::getId, app.getId()));
        app.setMatchStatus(ApplicationMatcher.PENDING);
        matchJobProducer.enqueueAfterCommit(app.getId());

        // 6. Build Response
        return mapToResponse(app, jobData.getTitle(), null);
    }

    @Override
    @Transactional
    public ApplicationResponse getApplicationDetailForEmployer(Long employerId, Long applicationId) {
        Application app = applicationDbMapper.selectById(applicationId);
        if (app == null) {
            throw new AppException(ErrorCode.APPLICATION_NOT_FOUND);
        }

        // Validate Ownership (Chỉ Employer sở hữu bài đăng mới được xem)
        if (!app.getEmployerId().equals(employerId)) {
            throw new AppException(ErrorCode.ACCESS_DENIED);
        }

        // AUTO-VIEWED LOGIC: Chuyển status sang VIEWED nếu đang là SUBMITTED
        if (app.getStatus() == ApplicationStatus.SUBMITTED) {
            Instant viewedNow = Instant.now();
            app.setStatus(ApplicationStatus.VIEWED);
            app.setViewedAt(viewedNow);
            app.setUpdatedAt(viewedNow);
            applicationDbMapper.updateById(app);
            statusHistoryMapper.insert(ApplicationStatusHistory.builder()
                    .applicationId(applicationId)
                    .fromStatus(ApplicationStatus.SUBMITTED.getValue())
                    .toStatus(ApplicationStatus.VIEWED.getValue())
                    .changedBy(employerId)
                    .note("Viewed by employer")
                    .changedAt(viewedNow)
                    .build());
        }

        // Fetch data enrichment (Student Profile & Job Title)
        String studentName = "Unknown";
        String studentAvatar = null;
        String jobTitle = "Unknown Job";

        // Lấy thông tin Student
        try {
            String fullName = candidateService.getFullNameByUserId(app.getStudentId());
            if (fullName != null) {
                studentName = fullName;
            }
        } catch (Exception e) {
            log.warn("Could not fetch student name for app {}: {}", applicationId, e.getMessage());
        }

        // Lấy thông tin Job (để hiển thị title)
        try {
            JobPostResponse jobRes = jobPostService.getPostDetail(app.getJobPostId());
            if (jobRes != null) {
                jobTitle = jobRes.getTitle();
            }
        } catch (Exception ignored) {
        }

        String cvUrl = s3FileStorageService.presignedUrl(app.getCvFileKeySnapshot());
        if (cvUrl == null) {
            try {
                var cvRes = cvService.findCvDetailById(app.getCvId(), app.getStudentId());
                if (cvRes != null) {
                    // uploaded file first, otherwise the exported PDF of an online CV
                    cvUrl = cvRes.getCvUrl() != null ? cvRes.getCvUrl() : cvRes.getPdfUrl();
                }
            } catch (Exception e) {
                log.warn("Failed to fetch CV URL for app {}: {}", applicationId, e.getMessage());
            }
        }

        // Map response
        ApplicationResponse response = mapToResponse(app, jobTitle, null);
        response.setStudentName(studentName);
        response.setStudentAvatar(studentAvatar);
        response.setCvUrl(cvUrl);

        return response;
    }

    @Override
    public List<ApplicationResponse> getMyApplications(Long studentId) {
        // Lấy list từ DB
        List<Application> apps = applicationDbMapper.selectList(
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getStudentId, studentId)
                        .orderByDesc(Application::getAppliedAt)
        );

        // Map sang response (Gọi Job Service để lấy Title)
        return apps.stream().map(app -> {
            String jobTitle = "Unknown Job";
            String companyName = "Unknown Company";

            try {
                JobPostResponse jobRes = jobPostService.getPostDetail(app.getJobPostId());
                if (jobRes != null) {
                    jobTitle = jobRes.getTitle();
                    companyName = "Company ID: " + jobRes.getCompanyId();
                }
            } catch (Exception ignored) {
            }

            return mapToResponse(app, jobTitle, companyName);
        }).collect(Collectors.toList());
    }

    // --- Helper Mapper ---
    private ApplicationResponse mapToResponse(Application app, String jobTitle, String companyName) {
        return ApplicationResponse.builder()
                .id(app.getId())
                .jobPostId(app.getJobPostId())
                .jobTitle(jobTitle)
                .companyName(companyName)
                .studentId(app.getStudentId())
                .cvId(app.getCvId())
                .coverLetter(app.getCoverLetter())
                .status(app.getStatus())
                .note(app.getNote())
                .appliedAt(app.getAppliedAt())
                .viewedAt(app.getViewedAt())
                .updatedAt(app.getUpdatedAt())
                .matchStatus(app.getMatchStatus())
                .matchScore(app.getMatchScore())
                .matchLevel(app.getMatchLevel())
                .matchExplanation(app.getMatchExplanation())
                .build();
    }

    @Override
    public Page<ApplicationResponse> getApplicationsByPostId(Long employerId, Long jobPostId, int page, int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Application> mpPage =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page + 1, size);

        LambdaQueryWrapper<Application> wrapper = new LambdaQueryWrapper<Application>()
                .eq(Application::getJobPostId, jobPostId)
                .eq(Application::getEmployerId, employerId)
                // Best AI match first; not-yet-scored (NULL) last instead of Postgres' default NULLS FIRST.
                .last("ORDER BY match_score DESC NULLS LAST, applied_at DESC");

        applicationDbMapper.selectPage(mpPage, wrapper);

        if (mpPage.getRecords().isEmpty()) {
            return Page.empty();
        }

        String jobTitle = "Unknown Job";
        try {
            JobPostResponse jobRes = jobPostService.getPostDetail(jobPostId);
            if (jobRes != null) jobTitle = jobRes.getTitle();
        } catch (Exception ignored) {
        }
        final String finalJobTitle = jobTitle;

        List<Long> studentIds = mpPage.getRecords().stream()
                .map(Application::getStudentId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, CandidateResponse> tempMap = new HashMap<>();

        if (!studentIds.isEmpty()) {
            try {
                List<CandidateResponse> profiles = candidateService.getBasicInfoBatch(studentIds);
                if (profiles != null) {
                    tempMap = profiles.stream()
                            .collect(Collectors.toMap(
                                    CandidateResponse::getUserId,
                                    Function.identity(),
                                    (existing, replacement) -> existing
                            ));
                }
            } catch (Exception e) {
                log.error("Failed to batch fetch profiles", e);
            }
        }

        final Map<Long, CandidateResponse> studentMap = tempMap;

        List<ApplicationResponse> responses = mpPage.getRecords().stream().map(app -> {
            CandidateResponse studentInfo = studentMap.get(app.getStudentId());

            String studentName = (studentInfo != null) ? studentInfo.getFullName() : "Unknown Candidate";
            String studentAvatar = (studentInfo != null) ? studentInfo.getAvatarUrl() : null;

            ApplicationResponse res = mapToResponse(app, finalJobTitle, null);
            res.setStudentName(studentName);
            res.setStudentAvatar(studentAvatar);

            return res;
        }).collect(Collectors.toList());

        return new PageImpl<>(responses, PageRequest.of(page, size), mpPage.getTotal());
    }

    @Override
    @Transactional
    public void updateApplicationStatus(Long employerId, Long applicationId, ApplicationStatus status, String note) {
        Application app = applicationDbMapper.selectById(applicationId);
        if (app == null) {
            throw new AppException(ErrorCode.APPLICATION_NOT_FOUND);
        }

        if (!app.getEmployerId().equals(employerId)) {
            throw new AppException(ErrorCode.ACCESS_DENIED);
        }

        if (status == ApplicationStatus.WITHDRAWN) {
            throw new AppException(ErrorCode.INVALID_STATUS_TRANSITION);
        }

        ApplicationStatus from = app.getStatus();
        if (from == ApplicationStatus.HIRED || from == ApplicationStatus.REJECTED || from == ApplicationStatus.WITHDRAWN) {
            throw new AppException(ErrorCode.INVALID_STATUS_TRANSITION);
        }

        app.setStatus(status);
        app.setNote(note);
        app.setUpdatedAt(Instant.now());

        applicationDbMapper.updateById(app);
        statusHistoryMapper.insert(ApplicationStatusHistory.builder()
                .applicationId(applicationId)
                .fromStatus(from.getValue())
                .toStatus(status.getValue())
                .changedBy(employerId)
                .note(note)
                .build());
    }

    /** Atomic in SQL so concurrent applications cannot lose an update; delta is an int, never user text. */
    private void adjustApplicationCount(Long jobPostId, int delta) {
        jobPostMapper.update(null, new LambdaUpdateWrapper<JobPost>()
                .setSql("application_count = GREATEST(application_count + " + delta + ", 0)")
                .eq(JobPost::getId, jobPostId));
    }
}
