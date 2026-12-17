package com.backend.itjob.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.itjob.auth.entity.UserAccount;
import com.backend.itjob.auth.mapper.db.UserAccountMapper;
import com.backend.itjob.common.notification.entity.Notification;
import com.backend.itjob.common.notification.mapper.db.NotificationDbMapper;
import com.backend.itjob.common.storage.S3FileStorageService;
import com.backend.itjob.cv.dto.CvDetailDto;
import com.backend.itjob.cv.entity.CV;
import com.backend.itjob.cv.mapper.db.CVDbMapper;
import com.backend.itjob.cv.service.CvService;
import com.backend.itjob.job.dto.response.JobPostResponse;
import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.service.JobPostService;
import com.backend.itjob.profile.dto.response.candidate.CandidateResponse;
import com.backend.itjob.profile.dto.response.candidate.skill.CandidateSkillResponse;
import com.backend.itjob.profile.entity.Company;
import com.backend.itjob.profile.entity.Education;
import com.backend.itjob.profile.mapper.db.CompanyDbMapper;
import com.backend.itjob.profile.mapper.db.EducationDbMapper;
import com.backend.itjob.profile.service.CandidateService;
import com.backend.itjob.profile.service.CandidateSkillService;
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
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;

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
    private final CandidateSkillService candidateSkillService;
    private final EducationDbMapper educationDbMapper;
    private final UserAccountMapper userAccountMapper;
    private final CompanyDbMapper companyDbMapper;
    private final NotificationDbMapper notificationDbMapper;
    private final ApplicationStatusHistoryDbMapper statusHistoryMapper;
    private final JobPostDbMapper jobPostMapper;
    private final MatchJobProducer matchJobProducer;

    @Override
    public boolean isCvInUse(Long candidateUserId, Long cvId) {
        return applicationDbMapper.exists(new LambdaQueryWrapper<Application>()
                .eq(Application::getCandidateUserId, candidateUserId)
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
    public ApplicationResponse applyJob(Long candidateUserId, ApplyRequest request) {
        if (request == null || request.getJobPostId() == null || request.getCvId() == null
                || (request.getCoverLetter() != null && request.getCoverLetter().length() > 5000)) {
            throw new AppException(ErrorCode.VALIDATION_FAILED);
        }

        // 1. Check duplicate apply. Only a rejected application may be re-submitted (the (job, candidate)
        // pair is unique, so that row is reused), and only after the cooldown and below the attempt cap.
        Application prior = applicationDbMapper.selectOne(
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getCandidateUserId, candidateUserId)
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
            cvData = cvService.findCvDetailById(request.getCvId(), candidateUserId);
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
                .candidateUserId(candidateUserId)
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
                .changedBy(candidateUserId)
                .note(prior != null ? "Re-applied (#" + app.getApplyCount() + ")" : "Initial submission")
                .changedAt(now)
                .build());

        // 5. Queue async CV<->JD matching; the worker runs after commit so the candidate gets an instant response
        applicationDbMapper.update(null, ApplicationMatcher.resetToPending().eq(Application::getId, app.getId()));
        app.setMatchStatus(ApplicationMatcher.PENDING);
        matchJobProducer.enqueueAfterCommit(app.getId());

        String companyName = resolveCompanyName(jobData.getCompanyId());
        pushNotification(candidateUserId, "APPLICATION_SUBMITTED",
                "Đã gửi hồ sơ ứng tuyển",
                "Đơn ứng tuyển vị trí " + jobData.getTitle() + " tại " + companyName + " đã được ghi nhận.",
                app.getJobPostId());
        if (jobData.getPostedBy() != null) {
            pushNotification(jobData.getPostedBy(), "NEW_APPLICATION",
                    "Có hồ sơ ứng tuyển mới",
                    "Tin tuyển dụng \"" + jobData.getTitle() + "\" vừa nhận được một hồ sơ ứng tuyển mới.",
                    app.getJobPostId());
        }

        // 6. Build Response
        return mapToResponse(app, jobData.getTitle(), companyName);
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
        boolean transitionedToViewed = false;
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
            transitionedToViewed = true;
        }

        JobPost jobPost = jobPostMapper.selectById(app.getJobPostId());
        String jobTitle = jobPost != null ? jobPost.getTitle() : "Unknown Job";
        String companyName = resolveCompanyName(app.getCompanyId() != null ? app.getCompanyId() : (jobPost != null ? jobPost.getCompanyId() : null));

        if (transitionedToViewed) {
            pushNotification(app.getCandidateUserId(), "APPLICATION_VIEWED",
                    "Nhà tuyển dụng đã xem CV của bạn",
                    companyName + " vừa xem hồ sơ ứng tuyển của bạn cho vị trí " + jobTitle + ".",
                    app.getJobPostId());
        }

        ApplicationResponse response = mapToResponse(app, jobTitle, companyName);
        enrichSingleCandidateInfo(response, app);
        response.setCvUrl(resolveCvUrl(app));

        return response;
    }

    @Override
    public List<ApplicationResponse> getMyApplications(Long candidateUserId) {
        // Lấy list từ DB
        List<Application> apps = applicationDbMapper.selectList(
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getCandidateUserId, candidateUserId)
                        .orderByDesc(Application::getAppliedAt)
        );

        // Map sang response (đọc trực tiếp JobPost + Company để hiển thị đúng kể cả khi tin đã ẩn/hết hạn)
        List<Long> postIds = apps.stream().map(Application::getJobPostId).filter(Objects::nonNull).distinct().toList();
        Map<Long, JobPost> jobMap = postIds.isEmpty() ? Collections.emptyMap()
                : jobPostMapper.selectBatchIds(postIds).stream()
                .collect(Collectors.toMap(JobPost::getId, Function.identity(), (a, b) -> a));

        List<Long> companyIds = apps.stream()
                .map(a -> a.getCompanyId() != null ? a.getCompanyId() : (jobMap.get(a.getJobPostId()) != null ? jobMap.get(a.getJobPostId()).getCompanyId() : null))
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, String> companyNames = companyIds.isEmpty() ? Collections.emptyMap()
                : companyDbMapper.selectBatchIds(companyIds).stream()
                .collect(Collectors.toMap(Company::getId, Company::getName, (a, b) -> a));

        return apps.stream().map(app -> {
            JobPost jp = jobMap.get(app.getJobPostId());
            String jobTitle = jp != null ? jp.getTitle() : "Unknown Job";
            Long cid = app.getCompanyId() != null ? app.getCompanyId() : (jp != null ? jp.getCompanyId() : null);
            String companyName = cid != null ? companyNames.getOrDefault(cid, "Doanh nghiệp") : "Doanh nghiệp";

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
                .candidateUserId(app.getCandidateUserId())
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
        return pageEmployerApplications(employerId, jobPostId, null, page, size);
    }

    @Override
    public Page<ApplicationResponse> getEmployerApplications(Long employerId, ApplicationStatus status, int page, int size) {
        return pageEmployerApplications(employerId, null, status, page, size);
    }

    /** jobPostId / status null = no filter on that column. */
    private Page<ApplicationResponse> pageEmployerApplications(Long employerId, Long jobPostId, ApplicationStatus status,
                                                               int page, int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Application> mpPage =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page + 1, size);

        LambdaQueryWrapper<Application> wrapper = new LambdaQueryWrapper<Application>()
                .eq(jobPostId != null, Application::getJobPostId, jobPostId)
                .eq(status != null, Application::getStatus, status)
                .eq(Application::getEmployerId, employerId)
                // Best AI fit (level, then score) first; still scoring next; AI failures (FAILED, never scored) at the bottom.
                .last("ORDER BY match_level DESC NULLS LAST, match_score DESC NULLS LAST, match_status IS NOT DISTINCT FROM 'FAILED', applied_at DESC, id DESC");

        applicationDbMapper.selectPage(mpPage, wrapper);

        if (mpPage.getRecords().isEmpty()) {
            return Page.empty();
        }

        List<Long> postIds = mpPage.getRecords().stream().map(Application::getJobPostId).distinct().toList();
        Map<Long, String> jobTitles = jobPostMapper.selectBatchIds(postIds).stream()
                .collect(Collectors.toMap(JobPost::getId, JobPost::getTitle, (a, b) -> a));

        List<Long> candidateUserIds = mpPage.getRecords().stream()
                .map(Application::getCandidateUserId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, CandidateResponse> tempMap = new HashMap<>();

        if (!candidateUserIds.isEmpty()) {
            try {
                List<CandidateResponse> profiles = candidateService.getBasicInfoBatch(candidateUserIds);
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

        final Map<Long, CandidateResponse> candidateMap = tempMap;

        Map<Long, String> emailMap = new HashMap<>();
        if (!candidateUserIds.isEmpty()) {
            try {
                List<UserAccount> users = userAccountMapper.selectBatchIds(candidateUserIds);
                if (users != null) {
                    emailMap = users.stream()
                            .filter(u -> u.getId() != null && u.getEmail() != null)
                            .collect(Collectors.toMap(UserAccount::getId, UserAccount::getEmail, (a, b) -> a));
                }
            } catch (Exception e) {
                log.warn("Failed to batch fetch candidate emails: {}", e.getMessage());
            }
        }
        final Map<Long, String> finalEmailMap = emailMap;

        Map<Long, String> gpaByCandidateProfileId = new HashMap<>();
        List<Long> profileIds = candidateMap.values().stream()
                .map(CandidateResponse::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (!profileIds.isEmpty()) {
            try {
                List<Education> edus = educationDbMapper.selectList(
                        new LambdaQueryWrapper<Education>().in(Education::getCandidateId, profileIds)
                );
                if (edus != null) {
                    edus.stream()
                            .filter(ed -> ed.getCandidateId() != null && ed.getGpa() != null)
                            .collect(Collectors.groupingBy(Education::getCandidateId))
                            .forEach((cid, list) -> {
                                Education best = list.stream()
                                        .max(Comparator.comparing(Education::getStartDate, Comparator.nullsFirst(Comparator.naturalOrder())))
                                        .orElse(list.get(0));
                                String scale = best.getGpaScale() != null ? best.getGpaScale().stripTrailingZeros().toPlainString() : "4";
                                gpaByCandidateProfileId.put(cid, String.format(Locale.US, "%.2f / %s", best.getGpa(), scale));
                            });
                }
            } catch (Exception e) {
                log.warn("Failed to batch fetch candidate GPAs: {}", e.getMessage());
            }
        }

        List<ApplicationResponse> responses = mpPage.getRecords().stream().map(app -> {
            CandidateResponse candidateInfo = candidateMap.get(app.getCandidateUserId());

            String candidateName = (candidateInfo != null && StringUtils.isNotBlank(candidateInfo.getFullName()))
                    ? candidateInfo.getFullName() : "Unknown Candidate";
            String candidateAvatar = (candidateInfo != null) ? candidateInfo.getAvatarUrl() : null;

            ApplicationResponse res = mapToResponse(app, jobTitles.getOrDefault(app.getJobPostId(), "Unknown Job"), null);
            res.setCandidateName(candidateName);
            res.setCandidateAvatar(candidateAvatar);
            res.setEmail(finalEmailMap.get(app.getCandidateUserId()));
            if (candidateInfo != null) {
                res.setCandidateHeadline(candidateInfo.getHeadline());
                res.setPhone(candidateInfo.getPhone());
                res.setExperienceYears(candidateInfo.getExperienceYears());
                res.setGpa(gpaByCandidateProfileId.get(candidateInfo.getId()));
            }
            res.setSkills(fetchSkillNames(app.getCandidateUserId()));
            res.setCvUrl(resolveCvUrl(app));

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
                .changedAt(Instant.now())
                .build());

        notifyCandidateStatusChanged(app, status, note);
    }

    private void enrichSingleCandidateInfo(ApplicationResponse res, Application app) {
        if (app.getCandidateUserId() == null) return;
        try {
            List<CandidateResponse> profiles = candidateService.getBasicInfoBatch(List.of(app.getCandidateUserId()));
            CandidateResponse info = (profiles != null && !profiles.isEmpty()) ? profiles.get(0) : null;
            if (info != null) {
                res.setCandidateName(StringUtils.defaultIfBlank(info.getFullName(), "Unknown Candidate"));
                res.setCandidateAvatar(info.getAvatarUrl());
                res.setCandidateHeadline(info.getHeadline());
                res.setPhone(info.getPhone());
                res.setExperienceYears(info.getExperienceYears());
                if (info.getId() != null) {
                    List<Education> edus = educationDbMapper.selectList(
                            new LambdaQueryWrapper<Education>().eq(Education::getCandidateId, info.getId())
                    );
                    if (edus != null && !edus.isEmpty()) {
                        edus.stream().filter(e -> e.getGpa() != null).findFirst().ifPresent(ed -> {
                            String scale = ed.getGpaScale() != null ? ed.getGpaScale().stripTrailingZeros().toPlainString() : "4";
                            res.setGpa(String.format(Locale.US, "%.2f / %s", ed.getGpa(), scale));
                        });
                    }
                }
            } else {
                res.setCandidateName("Unknown Candidate");
            }
        } catch (Exception e) {
            log.warn("Could not enrich candidate profile for app {}: {}", app.getId(), e.getMessage());
            res.setCandidateName("Unknown Candidate");
        }
        try {
            UserAccount ua = userAccountMapper.selectById(app.getCandidateUserId());
            if (ua != null) {
                res.setEmail(ua.getEmail());
            }
        } catch (Exception ignored) {
        }
        res.setSkills(fetchSkillNames(app.getCandidateUserId()));
    }

    private List<String> fetchSkillNames(Long candidateUserId) {
        if (candidateUserId == null) return Collections.emptyList();
        try {
            List<CandidateSkillResponse> list = candidateSkillService.getAllByCandidate(candidateUserId);
            if (list == null) return Collections.emptyList();
            return list.stream()
                    .map(CandidateSkillResponse::getSkillName)
                    .filter(StringUtils::isNotBlank)
                    .distinct()
                    .toList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private String resolveCvUrl(Application app) {
        String cvUrl = s3FileStorageService.presignedUrl(app.getCvFileKeySnapshot());
        if (cvUrl == null && app.getCvId() != null) {
            try {
                CV rawCv = cvDbMapper.selectById(app.getCvId());
                if (rawCv != null) {
                    cvUrl = s3FileStorageService.presignedUrl(
                            StringUtils.firstNonBlank(rawCv.getCvUrl(), rawCv.getPdfUrl()));
                }
            } catch (Exception ignored) {
            }
        }
        if (cvUrl == null && app.getCvId() != null && app.getCandidateUserId() != null) {
            try {
                CvDetailDto cvRes = cvService.findCvDetailById(app.getCvId(), app.getCandidateUserId());
                if (cvRes != null) {
                    cvUrl = cvRes.getCvUrl() != null ? cvRes.getCvUrl() : cvRes.getPdfUrl();
                }
            } catch (Exception e) {
                log.warn("Failed to resolve CV URL for app {}: {}", app.getId(), e.getMessage());
            }
        }
        return cvUrl;
    }

    private String resolveCompanyName(Long companyId) {
        if (companyId == null) return "Doanh nghiệp";
        try {
            Company company = companyDbMapper.selectById(companyId);
            if (company != null && StringUtils.isNotBlank(company.getName())) {
                return company.getName();
            }
        } catch (Exception ignored) {
        }
        return "Doanh nghiệp";
    }

    private void notifyCandidateStatusChanged(Application app, ApplicationStatus status, String note) {
        JobPost jp = jobPostMapper.selectById(app.getJobPostId());
        String jobTitle = jp != null ? jp.getTitle() : "vị trí ứng tuyển";
        String companyName = resolveCompanyName(app.getCompanyId() != null ? app.getCompanyId() : (jp != null ? jp.getCompanyId() : null));
        String title;
        String content;
        switch (status) {
            case VIEWED -> {
                title = "Nhà tuyển dụng đã xem CV của bạn";
                content = companyName + " vừa xem hồ sơ ứng tuyển của bạn cho vị trí " + jobTitle + ".";
            }
            case SHORTLISTED -> {
                title = "Hồ sơ của bạn đã vào vòng sơ tuyển";
                content = "Chúc mừng! " + companyName + " đã đưa hồ sơ của bạn vào danh sách tiềm năng cho vị trí " + jobTitle + ".";
            }
            case INTERVIEWING -> {
                title = "Bạn có lịch mời phỏng vấn mới";
                content = companyName + " đã chuyển hồ sơ vị trí " + jobTitle + " sang vòng phỏng vấn.";
            }
            case OFFERED, HIRED -> {
                title = "Chúc mừng! Cập nhật đề nghị / trúng tuyển";
                content = companyName + " đã cập nhật kết quả trúng tuyển cho vị trí " + jobTitle + ".";
            }
            case REJECTED -> {
                title = "Cập nhật kết quả ứng tuyển";
                content = "Hồ sơ cho vị trí " + jobTitle + " tại " + companyName + " hiện chưa phù hợp."
                        + (StringUtils.isNotBlank(note) ? " Ghi chú: " + note.strip() : "");
            }
            default -> {
                title = "Cập nhật trạng thái hồ sơ ứng tuyển";
                content = "Hồ sơ vị trí " + jobTitle + " tại " + companyName + " đã chuyển sang trạng thái " + status.getValue() + ".";
            }
        }
        pushNotification(app.getCandidateUserId(), "APPLICATION_" + status.name(), title, content, app.getJobPostId());
    }

    private void pushNotification(Long recipientId, String type, String title, String content, Long jobPostId) {
        if (recipientId == null) return;
        try {
            notificationDbMapper.insert(Notification.builder()
                    .recipientId(recipientId)
                    .type(type)
                    .title(title)
                    .content(content)
                    .referenceType("JOB_POST")
                    .referenceId(jobPostId != null ? jobPostId.toString() : null)
                    .read(false)
                    .createdAt(Instant.now())
                    .build());
        } catch (Exception e) {
            log.warn("Could not record notification for user {}: {}", recipientId, e.getMessage());
        }
    }

    /** Atomic in SQL so concurrent applications cannot lose an update; delta is an int, never user text. */
    private void adjustApplicationCount(Long jobPostId, int delta) {
        jobPostMapper.update(null, new LambdaUpdateWrapper<JobPost>()
                .setSql("application_count = GREATEST(application_count + " + delta + ", 0)")
                .eq(JobPost::getId, jobPostId));
    }
}
