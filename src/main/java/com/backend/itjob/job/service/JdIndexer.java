package com.backend.itjob.job.service;

import com.backend.itjob.common.client.AiMatchClient;
import com.backend.itjob.application.entity.Application;
import com.backend.itjob.application.mapper.db.ApplicationDbMapper;
import com.backend.itjob.application.matching.ApplicationMatcher;
import com.backend.itjob.application.matching.MatchJobProducer;
import com.backend.itjob.job.dto.response.JdDraftResponse;
import com.backend.itjob.job.dto.response.SkillResponse;
import com.backend.itjob.job.entity.JobPost;
import com.backend.itjob.job.entity.JobSkill;
import com.backend.itjob.job.entity.Skill;
import com.backend.itjob.job.enums.ImportanceLevel;
import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.mapper.db.JobPostDbMapper;
import com.backend.itjob.job.mapper.db.JobSkillDbMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * One JD per job post for the AI: the text candidates read on the job page is the text the AI extracts, embeds and
 * matches every CV against. The AI writes it on the same row (jd_hash, ai_level) and in job_requirements (vectors);
 * ai_status DONE says those match the post's current text.
 */
@Service
@RequiredArgsConstructor
public class JdIndexer {

    public static final String PENDING = "PENDING";
    public static final String DONE = "DONE";
    public static final String FAILED = "FAILED";

    private final JobPostDbMapper jobPostMapper;
    private final JobSkillDbMapper jobSkillMapper;
    private final SkillService skillService;
    private final AiMatchClient ai;
    private final ApplicationDbMapper applicationMapper;
    private final MatchJobProducer producer;

    /**
     * Uploaded JD file: the AI reads it, extracts the requirements and stores their vectors now; the employer gets the
     * fields to review. Creating the post with the returned jdText re-registers that same text (same id, no LLM call).
     */
    public JdDraftResponse draft(MultipartFile file) {
        var res = ai.registerJdFile(file);
        if (res == null || StringUtils.isBlank(res.jdText())) {
            throw new IllegalStateException("AI service returned no JD text");
        }
        List<AiMatchClient.Requirement> reqs = res.requirements() == null ? List.of() : res.requirements();
        String title = res.jdText().lines().map(String::strip).filter(StringUtils::isNotEmpty).findFirst().orElse("");
        String requirements = reqs.stream()
                .map(r -> "- " + r.text() + (r.required() ? "" : " (ưu tiên)"))
                .collect(Collectors.joining("\n"));
        // ponytail: loads the whole skill catalog to match names; switch to a lower(name) IN (...) query if it grows large.
        Map<String, Skill> catalog = skillService.list().stream()
                .collect(Collectors.toMap(k -> k.getName().strip().toLowerCase(), k -> k, (a, b) -> a));
        List<JdDraftResponse.Skill> skills = reqs.stream()
                .filter(r -> "hard_skill".equals(r.type()) && catalog.containsKey(r.text().strip().toLowerCase()))
                .collect(Collectors.toMap(r -> catalog.get(r.text().strip().toLowerCase()), r -> r, (a, b) -> a.required() ? a : b, LinkedHashMap::new))
                .entrySet().stream()
                .map(e -> new JdDraftResponse.Skill(e.getKey().getId().toString(), e.getKey().getName(),
                        (e.getValue().required() ? ImportanceLevel.HIGH : ImportanceLevel.MEDIUM).getValue(), e.getValue().required()))
                .toList();
        String level = res.level() == null ? null : StringUtils.capitalize(res.level());
        return new JdDraftResponse(res.jdText(), StringUtils.abbreviate(title, 200), level, requirements, skills);
    }

    /** Job-page sections that state the job and what it asks for; salary, benefits and location say nothing about fit. */
    public String jdText(JobPost job) {
        if (StringUtils.isNotBlank(job.getJdText())) {
            return job.getJdText(); // uploaded file: shown to candidates as is, and indexed when it was uploaded
        }
        List<JobSkill> skills = jobSkillMapper.selectList(new LambdaQueryWrapper<JobSkill>().eq(JobSkill::getJobId, job.getId()));
        String skillLine = null;
        if (skills != null && !skills.isEmpty()) {
            Map<UUID, String> names = skillService.getSkillsByIds(skills.stream().map(JobSkill::getSkillId).distinct().toList())
                    .stream().collect(Collectors.toMap(SkillResponse::getId, SkillResponse::getName, (a, b) -> a));
            skillLine = skills.stream()
                    .filter(s -> names.containsKey(s.getSkillId()))
                    .map(s -> names.get(s.getSkillId()) + (s.getImportanceLevel() == null ? "" : " (" + s.getImportanceLevel().getValue() + ")"))
                    .sorted() // stable order, so the same post always gives the same text and the same ai id
                    .collect(Collectors.joining(", "));
        }
        return Stream.of(part("", job.getTitle()), part("Vị trí: ", job.getPosition()), part("Cấp bậc: ", job.getLevel()),
                        part("Mô tả công việc:\n", job.getDescription()), part("Yêu cầu ứng viên:\n", job.getRequirements()),
                        part("Kỹ năng: ", skillLine))
                .filter(Objects::nonNull)
                .collect(Collectors.joining("\n\n"));
    }

    private static String part(String label, String value) {
        return StringUtils.isBlank(value) ? null : label + value.strip();
    }

    /** jd_hash of the post's current text; when not indexed yet the AI extracts it and stores its vectors on the post. */
    public String ensure(JobPost job) {
        if (DONE.equals(job.getAiStatus()) && job.getJdHash() != null) {
            return job.getJdHash();
        }
        String text = jdText(job);
        if (StringUtils.isBlank(text)) {
            throw new IllegalStateException("Job post " + job.getId() + " has no text");
        }
        var res = ai.registerJd(new AiMatchClient.JdRequest(job.getId().toString(), text,
                StringUtils.defaultIfBlank(job.getTitle(), "job-" + job.getId())));
        if (res == null || res.jdHash() == null) {
            throw new IllegalStateException("AI service returned no JD hash");
        }
        // An edit while the AI was working changed the text: stay unindexed, the edit already queued the new text.
        JobPost now = jobPostMapper.selectById(job.getId());
        if (now != null && text.equals(jdText(now))) {
            jobPostMapper.update(null, new LambdaUpdateWrapper<JobPost>()
                    .set(JobPost::getAiStatus, DONE)
                    .set(JobPost::getAiError, null)
                    .eq(JobPost::getId, job.getId()));
        }
        return res.jdHash();
    }

    /** Worker entry once a post is approved: index it, then re-score applications matched against an older version. */
    public void index(UUID jobPostId) {
        JobPost job = jobPostMapper.selectById(jobPostId);
        if (job == null || job.getStatus() != PostStatus.ACTIVE) {
            return; // hidden or edited again meanwhile: its next approval queues it again
        }
        String jdHash = ensure(job);
        List<Application> stale = applicationMapper.selectList(new LambdaQueryWrapper<Application>()
                .eq(Application::getJobPostId, jobPostId)
                .and(w -> w.ne(Application::getMatchStatus, ApplicationMatcher.PENDING).or().isNull(Application::getMatchStatus))
                .and(w -> w.ne(Application::getJdHash, jdHash).or().isNull(Application::getJdHash)));
        for (Application app : stale) {
            applicationMapper.update(null, ApplicationMatcher.resetToPending().eq(Application::getId, app.getId()));
            producer.enqueueAfterCommit(app.getId());
        }
    }

    public void markFailed(UUID jobPostId, String error) {
        jobPostMapper.update(null, new LambdaUpdateWrapper<JobPost>()
                .set(JobPost::getAiStatus, FAILED)
                .set(JobPost::getAiError, StringUtils.abbreviate(Objects.toString(error, "unknown"), 500))
                .eq(JobPost::getId, jobPostId));
    }
}
