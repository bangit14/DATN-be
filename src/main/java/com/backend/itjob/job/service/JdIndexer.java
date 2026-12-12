package com.backend.itjob.job.service;

import com.backend.itjob.application.entity.Application;
import com.backend.itjob.application.mapper.db.ApplicationDbMapper;
import com.backend.itjob.application.matching.ApplicationMatcher;
import com.backend.itjob.application.matching.MatchJobProducer;
import com.backend.itjob.cv.util.CvTextExtractor;
import com.backend.itjob.job.dto.response.JdDraftResponse;
import com.backend.itjob.job.dto.response.SkillResponse;
import com.backend.itjob.job.entity.JobPost;
import com.backend.itjob.job.entity.JobSkill;
import com.backend.itjob.job.entity.Skill;
import com.backend.itjob.job.enums.ErrorCode;
import com.backend.itjob.job.enums.PostStatus;
import com.backend.itjob.job.exception.AppException;
import com.backend.itjob.job.mapper.db.JobPostDbMapper;
import com.backend.itjob.job.mapper.db.JobSkillDbMapper;
import com.backend.itjob.job.mapper.db.SkillDbMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * One JD text per job: what candidates read is exactly what the AI scores. Two ways to get it:
 * an uploaded file (read here once, stored in jobs.jd_text) or the form fields (joined by {@link #jdText}).
 * Either way the AI receives that text as a .txt file (see ApplicationMatcher); the AI never sees the original PDF.
 */
@Service
@RequiredArgsConstructor
public class JdIndexer {

    private final JobPostDbMapper jobPostMapper;
    private final JobSkillDbMapper jobSkillMapper;
    private final SkillService skillService;
    private final SkillDbMapper skillMapper;
    private final ApplicationDbMapper applicationMapper;
    private final MatchJobProducer producer;

    /** Uploaded JD file (pdf/docx/txt): its text and the form fields read from it (JdParser), for the employer to review. */
    public JdDraftResponse draft(MultipartFile file) {
        String text;
        try (InputStream in = file.getInputStream()) {
            text = CvTextExtractor.extractText(in, file.getOriginalFilename());
        } catch (Exception e) {
            throw new AppException(ErrorCode.INVALID_JD_FILE);
        }
        text = normalize(text);
        if (text.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_JD_FILE); // scanned PDF (image only): the AI would reject it too
        }
        List<JdParser.CatalogSkill> catalog = skillMapper.selectList(new LambdaQueryWrapper<Skill>().eq(Skill::getIsActive, true))
                .stream().map(s -> new JdParser.CatalogSkill(s.getId(), s.getName())).toList();
        return JdParser.parse(text, catalog);
    }

    /** Job-page sections that state the job and what it asks for; salary, benefits and location say nothing about fit. */
    public String jdText(JobPost job) {
        if (StringUtils.isNotBlank(job.getJdText())) {
            return job.getJdText(); // uploaded file: shown to candidates as is
        }
        List<JobSkill> skills = jobSkillMapper.selectList(new LambdaQueryWrapper<JobSkill>().eq(JobSkill::getJobId, job.getId()));
        String skillLine = null;
        if (skills != null && !skills.isEmpty()) {
            Map<Long, String> names = skillService.getSkillsByIds(skills.stream().map(JobSkill::getSkillId).distinct().toList())
                    .stream().collect(Collectors.toMap(SkillResponse::getId, SkillResponse::getName, (a, b) -> a));
            skillLine = skills.stream()
                    .filter(s -> names.containsKey(s.getSkillId()))
                    .map(s -> names.get(s.getSkillId()) + (s.getImportanceLevel() == null ? "" : " (" + s.getImportanceLevel().getValue() + ")"))
                    .sorted() // stable order: the same post always gives the same text, so the AI reuses its extraction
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

    static String normalize(String text) {
        return Objects.toString(text, "").replace("\r\n", "\n").replace("\0", "").strip();
    }

    /** SHA-256 of a JD text: stored on each application, so an edited JD is spotted and re-scored. */
    public static String hash(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Worker entry once a post is saved and shown: re-score applications scored against an older text of it. */
    public void index(Long jobPostId) {
        JobPost job = jobPostMapper.selectById(jobPostId);
        if (job == null || job.getStatus() != PostStatus.ACTIVE) {
            return; // hidden or edited again meanwhile: its next publish queues it again
        }
        String jdHash = hash(jdText(job));
        List<Application> stale = applicationMapper.selectList(new LambdaQueryWrapper<Application>()
                .eq(Application::getJobPostId, jobPostId)
                .and(w -> w.ne(Application::getMatchStatus, ApplicationMatcher.PENDING).or().isNull(Application::getMatchStatus))
                .and(w -> w.ne(Application::getJdHash, jdHash).or().isNull(Application::getJdHash)));
        for (Application app : stale) {
            applicationMapper.update(null, ApplicationMatcher.resetToPending().eq(Application::getId, app.getId()));
            producer.enqueueAfterCommit(app.getId());
        }
    }
}
