package com.backend.itjob.application.matching;

import com.backend.itjob.common.client.AiMatchClient;
import com.backend.itjob.cv.dto.CvDetailDto;
import com.backend.itjob.cv.service.CvService;
import com.backend.itjob.application.entity.Application;
import com.backend.itjob.application.mapper.db.ApplicationDbMapper;
import com.backend.itjob.job.entity.JobPost;
import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.mapper.db.JobPostDbMapper;
import com.backend.itjob.job.service.JdIndexer;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Scores one application (CV vs job description) and stores the result. Throws on any failure so the worker can retry. */
@Service
@RequiredArgsConstructor
public class ApplicationMatcher {

    public static final String PENDING = "PENDING";
    public static final String DONE = "DONE";
    public static final String FAILED = "FAILED";

    private final ApplicationDbMapper applicationDbMapper;
    private final JobPostDbMapper jobPostMapper;
    private final CvService cvService;
    private final AiMatchClient aiMatchClient;
    private final JdIndexer jdIndexer;

    public void match(UUID applicationId) {
        Application app = applicationDbMapper.selectById(applicationId);
        if (app == null || DONE.equals(app.getMatchStatus())) {
            return; // deleted, or a redelivered job that already finished
        }
        JobPost job = jobPostMapper.selectById(app.getJobPostId());
        if (job == null) {
            throw new IllegalStateException("Job post " + app.getJobPostId() + " not found");
        }
        CvDetailDto cv = cvService.findCvDetailById(app.getCvId(), app.getStudentId());
        String cvText = cv == null ? null : StringUtils.firstNonBlank(cv.getRawText(), cv.getContentJson());
        if (StringUtils.isBlank(cvText)) {
            throw new IllegalStateException("Missing CV text for application " + applicationId);
        }

        // The JD the candidate read: indexed by the AI when the post was saved (or here, if that has not finished yet).
        if (!JdIndexer.DONE.equals(job.getAiStatus()) && job.getStatus() != PostStatus.ACTIVE) {
            // Hidden (or a legacy unapproved post): its text is not public. Showing it again re-queues this application.
            throw new IllegalStateException("Job post " + job.getId() + " is " + job.getStatus() + "; scored once it is shown");
        }
        jdIndexer.ensure(job);
        AiMatchClient.MatchResponse res;
        try {
            res = aiMatchClient.match(new AiMatchClient.MatchRequest(cvText, job.getId().toString(), "application-" + applicationId, false));
        } catch (FeignException.NotFound e) {
            // The post has no requirement vectors (rows deleted): mark it unindexed so the retry indexes it again.
            jobPostMapper.update(null, new LambdaUpdateWrapper<JobPost>().set(JobPost::getAiStatus, null).eq(JobPost::getId, job.getId()));
            throw new IllegalStateException("AI has no requirements for job post " + job.getId() + "; re-indexing on retry", e);
        }
        if (res == null || res.score() == null) {
            throw new IllegalStateException("AI service returned no score");
        }

        // cv_id guard: a re-apply with another CV meanwhile must not be overwritten by this stale result.
        applicationDbMapper.update(null, new LambdaUpdateWrapper<Application>()
                .set(Application::getMatchStatus, DONE)
                .set(Application::getMatchScore, res.score())
                .set(Application::getMatchLevel, res.level())
                .set(Application::getMatchExplanation, res.explanation())
                .set(Application::getJdHash, res.jdHash())
                .set(Application::getAiCvId, res.cvId())
                .set(Application::getMatchError, null)
                .set(Application::getMatchedAt, Instant.now())
                .eq(Application::getId, applicationId)
                .eq(Application::getCvId, app.getCvId()));
    }

    /** Clears the previous result and marks the application to be scored; add the row condition, then queue it. */
    public static LambdaUpdateWrapper<Application> resetToPending() {
        return new LambdaUpdateWrapper<Application>()
                .set(Application::getMatchStatus, PENDING)
                .set(Application::getMatchScore, null)
                .set(Application::getMatchLevel, null)
                .set(Application::getMatchExplanation, null)
                .set(Application::getJdHash, null)
                .set(Application::getAiCvId, null)
                .set(Application::getMatchError, null)
                .set(Application::getMatchedAt, null);
    }

    public void markFailed(UUID applicationId, String error) {
        applicationDbMapper.update(null, new LambdaUpdateWrapper<Application>()
                .set(Application::getMatchStatus, FAILED)
                .set(Application::getMatchError, StringUtils.abbreviate(Objects.toString(error, "unknown"), 500))
                .eq(Application::getId, applicationId)
                .ne(Application::getMatchStatus, DONE));
    }
}
