package com.backend.itjob.cv.service;

import com.backend.itjob.application.entity.Application;
import com.backend.itjob.application.mapper.db.ApplicationDbMapper;
import com.backend.itjob.application.matching.ApplicationMatcher;
import com.backend.itjob.common.client.AiMatchClient;
import com.backend.itjob.cv.dto.CvPageRequest;
import com.backend.itjob.cv.dto.EmployerCvResponse;
import com.backend.itjob.cv.dto.TalentPoolMatchResponse;
import com.backend.itjob.cv.dto.response.ListDataRes;
import com.backend.itjob.cv.entity.CV;
import com.backend.itjob.cv.entity.TalentPoolMatch;
import com.backend.itjob.cv.mapper.db.CVDbMapper;
import com.backend.itjob.cv.mapper.db.TalentPoolMatchDbMapper;
import com.backend.itjob.job.entity.JobPost;
import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.mapper.db.JobPostDbMapper;
import com.backend.itjob.job.service.JdIndexer;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Hourly scheduled AI matching for Employer Talent Pool:
 * - Periodically (~1 hour) scans all ACTIVE jobs against public/shared CVs,
 *   calls AiMatchClient (/score), and persists results into PostgreSQL table `talent_pool_matches`.
 * - When an employer opens Talent Pool, results are served directly from `talent_pool_matches`
 *   filtered by match_level >= minLevel (no blocking AI calls). Candidates who already applied to that job are
 *   left out (they are in its application list), and so are scores made against an older text of the JD.
 * - If a new or edited job has no DB rows for its current JD yet (or employer clicks manual refresh), triggers an async scan.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TalentPoolMatchingService {

    private final CvService cvService;
    private final CVDbMapper cvDbMapper;
    private final JobPostDbMapper jobPostDbMapper;
    private final TalentPoolMatchDbMapper talentPoolMatchDbMapper;
    private final ApplicationDbMapper applicationDbMapper;
    private final JdIndexer jdIndexer;
    private final AiMatchClient aiMatchClient;

    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final AtomicBoolean batchRunning = new AtomicBoolean(false);
    private final Set<Long> inFlightJobs = ConcurrentHashMap.newKeySet();

    @PreDestroy
    void shutdown() {
        executor.shutdownNow();
    }

    /**
     * Runs every 1 hour (3,600,000 ms) after startup delay of 60s.
     * Matches every ACTIVE job against all public/shared default CVs and persists scores to DB.
     */
    @Scheduled(fixedDelayString = "${integrations.ai-match.talent-pool-interval-ms:3600000}", initialDelay = 60000L)
    public void runHourlyTalentPoolMatching() {
        if (!batchRunning.compareAndSet(false, true)) {
            log.debug("Hourly talent pool matching already running; skipping overlapping tick.");
            return;
        }
        try {
            List<JobPost> activeJobs = jobPostDbMapper.selectList(new LambdaQueryWrapper<JobPost>()
                    .eq(JobPost::getStatus, PostStatus.ACTIVE)
                    .orderByDesc(JobPost::getCreatedAt));
            if (activeJobs.isEmpty()) {
                return;
            }

            List<EmployerCvResponse> publicCvs = fetchAllPublicCvs(null, null, null);
            if (publicCvs.isEmpty()) {
                return;
            }

            Map<Long, CV> rawCvMap = loadRawCvs(publicCvs);
            log.info("Hourly talent pool AI matching started: activeJobs={}, publicCvs={}", activeJobs.size(), publicCvs.size());

            int scoredPairs = 0;
            for (JobPost job : activeJobs) {
                try {
                    scoredPairs += matchJobAgainstPublicCvs(job, publicCvs, rawCvMap, false);
                } catch (Exception e) {
                    log.warn("Hourly talent pool matching failed for job={}: {}", job.getId(), e.getMessage());
                }
            }
            log.info("Hourly talent pool AI matching finished: newlyScoredPairs={}", scoredPairs);
        } catch (Exception e) {
            log.warn("Hourly talent pool matching aborted: {}", e.getMessage());
        } finally {
            batchRunning.set(false);
        }
    }

    /**
     * Serves pre-computed AI matching results directly from PostgreSQL `talent_pool_matches`.
     */
    public TalentPoolMatchResponse getMatchedTalentPool(
            Long employerUserId,
            Long requestedJobPostId,
            int minLevel,
            String keyword,
            String skill,
            String location
    ) {
        JobPost job = resolveEmployerJob(employerUserId, requestedJobPostId);
        if (job == null) {
            return TalentPoolMatchResponse.builder()
                    .scanning(false)
                    .totalCandidates(0)
                    .scoredCount(0)
                    .matchedCount(0)
                    .list(Collections.emptyList())
                    .build();
        }

        Set<Long> applicants = applicationDbMapper.selectList(new LambdaQueryWrapper<Application>()
                        .select(Application::getCandidateUserId)
                        .eq(Application::getJobPostId, job.getId()))
                .stream().map(Application::getCandidateUserId).collect(Collectors.toSet());
        List<EmployerCvResponse> publicCvs = fetchAllPublicCvs(keyword, skill, location).stream()
                .filter(cv -> !applicants.contains(cv.getCandidateUserId()))
                .toList();
        if (publicCvs.isEmpty()) {
            return TalentPoolMatchResponse.builder()
                    .jobPostId(job.getId())
                    .jobTitle(job.getTitle())
                    .scanning(inFlightJobs.contains(job.getId()))
                    .totalCandidates(0)
                    .scoredCount(0)
                    .matchedCount(0)
                    .list(Collections.emptyList())
                    .build();
        }

        List<TalentPoolMatch> dbRows = talentPoolMatchDbMapper.selectList(
                new LambdaQueryWrapper<TalentPoolMatch>()
                        .eq(TalentPoolMatch::getJobId, job.getId())
                        .eq(TalentPoolMatch::getJdHash, JdIndexer.hash(jdIndexer.jdText(job)))
        );

        // New job, or JD edited since the last hourly scan -> kick off a one-time async scan
        if (dbRows.isEmpty()) {
            triggerJobScoringAsync(job.getId(), false);
            return TalentPoolMatchResponse.builder()
                    .jobPostId(job.getId())
                    .jobTitle(job.getTitle())
                    .scanning(true)
                    .totalCandidates(publicCvs.size())
                    .scoredCount(0)
                    .matchedCount(0)
                    .list(Collections.emptyList())
                    .build();
        }

        Map<Long, TalentPoolMatch> matchByCvId = dbRows.stream()
                .collect(Collectors.toMap(TalentPoolMatch::getCvId, Function.identity(), (a, b) -> a));

        OffsetDateTime lastMatchedAt = dbRows.stream()
                .map(r -> r.getMatchedAt() != null ? r.getMatchedAt() : r.getUpdatedAt())
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);

        int scoredCount = 0;
        List<EmployerCvResponse> matched = new ArrayList<>();

        for (EmployerCvResponse item : publicCvs) {
            if (item.getId() == null) continue;
            TalentPoolMatch m = matchByCvId.get(item.getId());
            if (m == null) continue;

            if (ApplicationMatcher.DONE.equals(m.getMatchStatus())
                    || ApplicationMatcher.FAILED.equals(m.getMatchStatus())) {
                scoredCount++;
            }

            if (ApplicationMatcher.DONE.equals(m.getMatchStatus())
                    && m.getMatchLevel() != null
                    && m.getMatchLevel() >= minLevel) {
                item.setMatchStatus(m.getMatchStatus());
                item.setMatchScore(m.getMatchScore());
                item.setMatchLevel(m.getMatchLevel());
                item.setMatchExplanation(m.getMatchExplanation());
                matched.add(item);
            }
        }

        matched.sort(Comparator
                .comparing((EmployerCvResponse r) -> r.getMatchLevel() != null ? r.getMatchLevel() : -1).reversed()
                .thenComparing(Comparator.comparing((EmployerCvResponse r) -> r.getMatchScore() != null ? r.getMatchScore() : -1e9).reversed()));

        return TalentPoolMatchResponse.builder()
                .jobPostId(job.getId())
                .jobTitle(job.getTitle())
                .scanning(inFlightJobs.contains(job.getId()))
                .totalCandidates(publicCvs.size())
                .scoredCount(scoredCount)
                .matchedCount(matched.size())
                .lastMatchedAt(lastMatchedAt)
                .list(matched)
                .build();
    }

    /**
     * Manual refresh endpoint for an employer to re-run AI matching for a specific job immediately.
     */
    public boolean refreshJobMatches(Long employerUserId, Long requestedJobPostId) {
        JobPost job = resolveEmployerJob(employerUserId, requestedJobPostId);
        if (job == null) {
            return false;
        }
        return triggerJobScoringAsync(job.getId(), true);
    }

    private boolean triggerJobScoringAsync(Long jobId, boolean forceRefresh) {
        if (!inFlightJobs.add(jobId)) {
            return false;
        }
        executor.submit(() -> {
            try {
                JobPost job = jobPostDbMapper.selectById(jobId);
                if (job == null) return;
                List<EmployerCvResponse> publicCvs = fetchAllPublicCvs(null, null, null);
                if (publicCvs.isEmpty()) return;
                Map<Long, CV> rawCvMap = loadRawCvs(publicCvs);
                matchJobAgainstPublicCvs(job, publicCvs, rawCvMap, forceRefresh);
            } catch (Exception e) {
                log.warn("Async talent pool scoring failed for job={}: {}", jobId, e.getMessage());
            } finally {
                inFlightJobs.remove(jobId);
            }
        });
        return true;
    }

    private int matchJobAgainstPublicCvs(
            JobPost job,
            List<EmployerCvResponse> publicCvs,
            Map<Long, CV> rawCvMap,
            boolean forceRefresh
    ) {
        String jdText = jdIndexer.jdText(job);
        if (StringUtils.isBlank(jdText)) {
            return 0;
        }
        String jdHash = JdIndexer.hash(jdText);

        Map<Long, TalentPoolMatch> existingByCvId = talentPoolMatchDbMapper.selectList(
                new LambdaQueryWrapper<TalentPoolMatch>()
                        .eq(TalentPoolMatch::getJobId, job.getId())
        ).stream().collect(Collectors.toMap(TalentPoolMatch::getCvId, Function.identity(), (a, b) -> a));

        int scored = 0;
        for (EmployerCvResponse item : publicCvs) {
            Long cvId = item.getId();
            if (cvId == null) continue;

            TalentPoolMatch existing = existingByCvId.get(cvId);
            if (!forceRefresh
                    && existing != null
                    && ApplicationMatcher.DONE.equals(existing.getMatchStatus())
                    && Objects.equals(jdHash, existing.getJdHash())) {
                continue;
            }

            String cvText = buildCvText(rawCvMap.get(cvId), item);
            if (cvText == null || cvText.length() < 50) {
                upsertMatch(existing, job.getId(), cvId, item.getCandidateUserId(), jdHash,
                        ApplicationMatcher.FAILED, null, null, null, null);
                continue;
            }

            try {
                AiMatchClient.ScoreResponse res = aiMatchClient.score(
                        job.getId().toString(), AiMatchClient.txt("jd-" + job.getId(), jdText),
                        cvId.toString(), AiMatchClient.txt("cv-" + cvId, cvText)
                );
                if (res != null && res.score() != null) {
                    upsertMatch(existing, job.getId(), cvId, item.getCandidateUserId(), jdHash,
                            ApplicationMatcher.DONE, res.score(), res.level(),
                            ApplicationMatcher.explain(res.explanation()), res.modelVersion());
                    scored++;
                } else {
                    upsertMatch(existing, job.getId(), cvId, item.getCandidateUserId(), jdHash,
                            ApplicationMatcher.FAILED, null, null, null, null);
                }
            } catch (Exception e) {
                log.warn("Talent pool AI scoring failed for job={} cv={}: {}", job.getId(), cvId, e.getMessage());
                upsertMatch(existing, job.getId(), cvId, item.getCandidateUserId(), jdHash,
                        ApplicationMatcher.FAILED, null, null, null, null);
            }
        }
        return scored;
    }

    private void upsertMatch(
            TalentPoolMatch existing,
            Long jobId,
            Long cvId,
            Long candidateUserId,
            String jdHash,
            String status,
            Double score,
            Integer level,
            String explanation,
            String modelVersion
    ) {
        OffsetDateTime now = OffsetDateTime.now();
        if (existing == null) {
            existing = talentPoolMatchDbMapper.selectOne(new LambdaQueryWrapper<TalentPoolMatch>()
                    .eq(TalentPoolMatch::getJobId, jobId)
                    .eq(TalentPoolMatch::getCvId, cvId)
                    .last("LIMIT 1"));
        }
        if (existing != null) {
            existing.setCandidateUserId(candidateUserId);
            existing.setJdHash(jdHash);
            existing.setMatchStatus(status);
            existing.setMatchScore(score);
            existing.setMatchLevel(level);
            existing.setMatchExplanation(explanation);
            existing.setMatchModelVersion(modelVersion);
            existing.setMatchedAt(now);
            existing.setUpdatedAt(now);
            talentPoolMatchDbMapper.updateById(existing);
        } else {
            TalentPoolMatch entity = TalentPoolMatch.builder()
                    .jobId(jobId)
                    .cvId(cvId)
                    .candidateUserId(candidateUserId)
                    .jdHash(jdHash)
                    .matchStatus(status)
                    .matchScore(score)
                    .matchLevel(level)
                    .matchExplanation(explanation)
                    .matchModelVersion(modelVersion)
                    .matchedAt(now)
                    .updatedAt(now)
                    .build();
            talentPoolMatchDbMapper.insert(entity);
        }
    }

    private List<EmployerCvResponse> fetchAllPublicCvs(String keyword, String skill, String location) {
        CvPageRequest pageReq = new CvPageRequest();
        pageReq.setPageIndex(1);
        pageReq.setPageSize(200);
        pageReq.setIsDefault(true);
        pageReq.setKeyword(StringUtils.trimToNull(keyword));
        pageReq.setSkill(StringUtils.trimToNull(skill));
        pageReq.setLocation(StringUtils.trimToNull(location));

        ListDataRes<EmployerCvResponse> publicPage = cvService.filterCvsForEmployer(pageReq);
        return (publicPage != null && publicPage.getList() != null)
                ? publicPage.getList() : Collections.emptyList();
    }

    private Map<Long, CV> loadRawCvs(List<EmployerCvResponse> publicCvs) {
        List<Long> cvIds = publicCvs.stream()
                .map(EmployerCvResponse::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (cvIds.isEmpty()) return Collections.emptyMap();
        return cvDbMapper.selectBatchIds(cvIds).stream()
                .collect(Collectors.toMap(CV::getId, Function.identity(), (a, b) -> a));
    }

    private JobPost resolveEmployerJob(Long employerUserId, Long requestedJobPostId) {
        if (requestedJobPostId != null) {
            JobPost post = jobPostDbMapper.selectById(requestedJobPostId);
            if (post != null && Objects.equals(post.getPostedBy(), employerUserId)) {
                return post;
            }
            return null;
        }
        JobPost active = jobPostDbMapper.selectOne(new LambdaQueryWrapper<JobPost>()
                .eq(JobPost::getPostedBy, employerUserId)
                .eq(JobPost::getStatus, PostStatus.ACTIVE)
                .orderByDesc(JobPost::getCreatedAt)
                .last("LIMIT 1"));
        if (active != null) return active;
        return jobPostDbMapper.selectOne(new LambdaQueryWrapper<JobPost>()
                .eq(JobPost::getPostedBy, employerUserId)
                .orderByDesc(JobPost::getCreatedAt)
                .last("LIMIT 1"));
    }

    private String buildCvText(CV rawCv, EmployerCvResponse item) {
        if (rawCv != null) {
            String raw = StringUtils.firstNonBlank(rawCv.getRawText(), rawCv.getContentJson());
            if (StringUtils.isNotBlank(raw) && raw.strip().length() >= 50) {
                return raw.strip();
            }
        }
        List<String> parts = new ArrayList<>();
        if (StringUtils.isNotBlank(item.getFullName())) parts.add("Ứng viên: " + item.getFullName().strip());
        if (StringUtils.isNotBlank(item.getHeadline())) parts.add("Vị trí / Tiêu đề: " + item.getHeadline().strip());
        if (item.getExperienceYears() != null) parts.add("Kinh nghiệm: " + item.getExperienceYears() + " năm");
        if (item.getSkills() != null && !item.getSkills().isEmpty()) {
            parts.add("Kỹ năng: " + String.join(", ", item.getSkills()));
        }
        if (StringUtils.isNotBlank(item.getAddress())) parts.add("Địa điểm: " + item.getAddress().strip());
        String joined = String.join("\n", parts).strip();
        return joined.length() >= 50 ? joined : null;
    }
}
