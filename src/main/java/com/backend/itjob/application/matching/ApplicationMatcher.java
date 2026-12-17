package com.backend.itjob.application.matching;

import com.backend.itjob.common.client.AiMatchClient;
import com.backend.itjob.cv.dto.CvDetailDto;
import com.backend.itjob.cv.service.CvService;
import com.backend.itjob.application.entity.Application;
import com.backend.itjob.application.mapper.db.ApplicationDbMapper;
import com.backend.itjob.job.entity.JobPost;
import com.backend.itjob.job.mapper.db.JobPostDbMapper;
import com.backend.itjob.job.service.JdIndexer;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/** Scores one application (CV vs job description) with POST /score and stores the result. Throws on any failure so the worker can retry. */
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

    public void match(Long applicationId) {
        Application app = applicationDbMapper.selectById(applicationId);
        if (app == null || DONE.equals(app.getMatchStatus())) {
            return; // deleted, or a redelivered job that already finished
        }
        JobPost job = jobPostMapper.selectById(app.getJobPostId());
        if (job == null) {
            throw new IllegalStateException("Job post " + app.getJobPostId() + " not found");
        }
        String cvText = app.getCvRawTextSnapshot();
        if (StringUtils.isBlank(cvText)) {
            CvDetailDto cv = cvService.findCvDetailById(app.getCvId(), app.getCandidateUserId());
            cvText = cv == null ? null : StringUtils.firstNonBlank(cv.getRawText(), cv.getContentJson());
        }
        if (StringUtils.isBlank(cvText)) {
            throw new IllegalStateException("Missing CV text for application " + applicationId);
        }
        String jdText = jdIndexer.jdText(job);
        if (StringUtils.isBlank(jdText)) {
            throw new IllegalStateException("Job post " + job.getId() + " has no text");
        }

        AiMatchClient.ScoreResponse res = aiMatchClient.score(
                job.getId().toString(), AiMatchClient.txt("jd-" + job.getId(), jdText),
                app.getCvId().toString(), AiMatchClient.txt("cv-" + app.getCvId(), cvText));
        if (res == null || res.score() == null) {
            throw new IllegalStateException("AI service returned no score");
        }

        // cv_id guard: a re-apply with another CV meanwhile must not be overwritten by this stale result.
        applicationDbMapper.update(null, new LambdaUpdateWrapper<Application>()
                .set(Application::getMatchStatus, DONE)
                .set(Application::getMatchScore, BigDecimal.valueOf(res.score()))
                .set(Application::getMatchLevel, res.level())
                .set(Application::getMatchExplanation, explain(res.explanation()))
                .set(Application::getMatchModelVersion, res.modelVersion())
                .set(Application::getJdHash, JdIndexer.hash(jdText))
                .set(Application::getMatchError, null)
                .set(Application::getMatchedAt, Instant.now())
                .eq(Application::getId, applicationId)
                .eq(Application::getCvId, app.getCvId()));
    }

    /** Summary, gaps and per-requirement breakdown (weight, coverage, CV evidence). The frontend parses these lines (utils/matchExplanation.js): change both together. */
    public static String explain(AiMatchClient.Explanation e) {
        if (e == null) {
            return null;
        }
        List<String> lines = new ArrayList<>();
        String summary = StringUtils.trimToNull(e.summary());
        if (summary != null) {
            lines.add(summary);
        }
        if (e.gaps() != null && (summary == null || !summary.contains("Ngoài ra "))) {
            for (String g : e.gaps()) {
                if (StringUtils.isNotBlank(g)) {
                    lines.add("- " + g.strip());
                }
            }
        }
        if (e.requirements() != null && !e.requirements().isEmpty()) {
            List<AiMatchClient.RequirementMatch> sorted = e.requirements().stream()
                    .filter(r -> r != null && StringUtils.isNotBlank(r.requirement()))
                    .sorted(Comparator.comparingDouble((AiMatchClient.RequirementMatch r) -> r.weight() != null ? r.weight() : 0.0).reversed())
                    .toList();
            if (!sorted.isEmpty()) {
                List<AiMatchClient.RequirementMatch> top = new ArrayList<>();
                double cumWeight = 0.0;
                for (AiMatchClient.RequirementMatch r : sorted) {
                    top.add(r);
                    cumWeight += r.weight() != null ? r.weight() : 0.0;
                    if (cumWeight >= 0.90 || top.size() >= 8) {
                        break;
                    }
                }
                int pctTotal = (int) Math.min(100, Math.round(cumWeight * 100));
                if (!lines.isEmpty()) {
                    lines.add("");
                }
                lines.add("Các yêu cầu mô hình dựa vào nhiều nhất (" + pctTotal + "% trọng số):");
                for (AiMatchClient.RequirementMatch r : top) {
                    boolean met = Boolean.TRUE.equals(r.met());
                    boolean req = !Boolean.FALSE.equals(r.required());
                    int wPct = (int) Math.round((r.weight() != null ? r.weight() : 0.0) * 100);
                    String head = (met ? "✔ Đã đáp ứng " : "✘ Chưa đáp ứng ")
                            + (req ? "[Bắt buộc] " : "[Ưu tiên] ")
                            + r.requirement().strip()
                            + " (trọng số " + wPct + "%)";
                    lines.add(head);
                    if (StringUtils.isNotBlank(r.evidence())) {
                        String cov = String.format(Locale.US, "%.2f", r.coverage() != null ? r.coverage() : 0.0);
                        lines.add("  ← CV: \"" + r.evidence().strip() + "\" (độ phủ " + cov + ")");
                    }
                }
                int rest = sorted.size() - top.size();
                if (rest > 0) {
                    int restPct = Math.max(0, 100 - pctTotal);
                    lines.add("… " + rest + " yêu cầu còn lại chiếm " + restPct + "% trọng số.");
                }
            }
        }
        String text = String.join("\n", lines).strip();
        return text.isEmpty() ? null : text;
    }

    /** Clears the previous result and marks the application to be scored; add the row condition, then queue it. */
    public static LambdaUpdateWrapper<Application> resetToPending() {
        return new LambdaUpdateWrapper<Application>()
                .set(Application::getMatchStatus, PENDING)
                .set(Application::getMatchScore, null)
                .set(Application::getMatchLevel, null)
                .set(Application::getMatchExplanation, null)
                .set(Application::getMatchModelVersion, null)
                .set(Application::getJdHash, null)
                .set(Application::getMatchError, null)
                .set(Application::getMatchedAt, null);
    }

    public void markFailed(Long applicationId, String error) {
        applicationDbMapper.update(null, new LambdaUpdateWrapper<Application>()
                .set(Application::getMatchStatus, FAILED)
                .set(Application::getMatchError, StringUtils.abbreviate(Objects.toString(error, "unknown"), 500))
                .eq(Application::getId, applicationId)
                .ne(Application::getMatchStatus, DONE));
    }
}
