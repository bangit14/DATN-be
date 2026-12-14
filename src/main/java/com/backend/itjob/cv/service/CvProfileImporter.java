package com.backend.itjob.cv.service;

import com.backend.itjob.cv.dto.CvUploadedEvent;
import com.backend.itjob.cv.entity.CV;
import com.backend.itjob.cv.mapper.db.CVDbMapper;
import com.backend.itjob.cv.util.CvProfileParser;
import com.backend.itjob.cv.util.CvProfileParser.ParsedCv;
import com.backend.itjob.profile.dto.request.candidate.CandidateUpdateRequest;
import com.backend.itjob.profile.dto.request.candidate.education.EducationCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.experience.ExperienceCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.project.ProjectCreateRequest;
import com.backend.itjob.profile.dto.request.candidate.skill.CandidateSkillCreateRequest;
import com.backend.itjob.profile.dto.response.candidate.CandidateResponse;
import com.backend.itjob.profile.entity.Skill;
import com.backend.itjob.profile.mapper.db.SkillDbMapper;
import com.backend.itjob.profile.service.CandidateService;
import com.backend.itjob.profile.service.CandidateSkillService;
import com.backend.itjob.profile.service.EducationService;
import com.backend.itjob.profile.service.ExperienceService;
import com.backend.itjob.profile.service.ProjectService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * After a CV upload commits, fills the candidate's profile sections from the CV text.
 * Only sections that are still empty are filled, so manual edits and earlier imports are never overwritten.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CvProfileImporter {

    private final CVDbMapper cvDbMapper;
    private final CandidateService candidateService;
    private final EducationService educationService;
    private final ExperienceService experienceService;
    private final ProjectService projectService;
    private final CandidateSkillService candidateSkillService;
    private final SkillDbMapper skillDbMapper;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCvUploaded(CvUploadedEvent event) {
        CV cv = cvDbMapper.selectById(event.cvId());
        if (cv == null || cv.getCandidateUserId() == null || event.rawText() == null || event.rawText().isBlank()) {
            return;
        }
        Long userId = cv.getCandidateUserId();
        // profile services are @PreAuthorize-guarded and this async thread has no request auth: act as the CV owner
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(userId.toString(), null,
                List.of(new SimpleGrantedAuthority("ROLE_CANDIDATE"), new SimpleGrantedAuthority("CANDIDATE"))));
        SecurityContextHolder.setContext(context);
        try {
            importInto(userId, CvProfileParser.parse(event.rawText()));
        } catch (Exception ex) {
            log.error("Profile import from CV {} failed for user {}: {}", event.cvId(), userId, ex.getMessage(), ex);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    void importInto(Long userId, ParsedCv parsed) {
        CandidateResponse profile = candidateService.getByUserId(userId);

        CandidateUpdateRequest basics = new CandidateUpdateRequest();
        boolean basicsChanged = false;
        if (isBlank(profile.getSummary()) && isBlank(profile.getBio()) && !isBlank(parsed.summary())) {
            basics.setSummary(parsed.summary());
            basics.setBio(parsed.summary());
            basicsChanged = true;
        }
        if ((profile.getLanguages() == null || profile.getLanguages().isEmpty()) && !parsed.languages().isEmpty()) {
            basics.setLanguages(parsed.languages().stream()
                    .map(l -> Map.of("name", l.name(), "level", l.level()))
                    .toList());
            basicsChanged = true;
        }
        if (basicsChanged) {
            run("basics", () -> candidateService.updateProfile(userId, basics));
        }

        if (educationService.getAllByCandidate(userId).isEmpty()) {
            for (var e : parsed.educations()) {
                EducationCreateRequest req = new EducationCreateRequest();
                req.setSchool(e.school());
                req.setMajor(e.major());
                req.setDegree(e.degree());
                req.setGpa(e.gpa());
                req.setDescription(e.description());
                req.setStartDate(e.startDate());
                req.setEndDate(e.endDate());
                run("education " + e.school(), () -> educationService.create(userId, req));
            }
        }

        if (experienceService.getAllByCandidate(userId).isEmpty()) {
            for (var e : parsed.experiences()) {
                ExperienceCreateRequest req = new ExperienceCreateRequest();
                req.setCompanyName(e.companyName());
                req.setPosition(e.position());
                req.setDescription(e.description());
                req.setCurrent(e.current());
                req.setStartDate(e.startDate());
                req.setEndDate(e.endDate());
                run("experience " + e.companyName(), () -> experienceService.create(userId, req));
            }
        }

        if (projectService.getAllByCandidate(userId).isEmpty()) {
            for (var p : parsed.projects()) {
                ProjectCreateRequest req = new ProjectCreateRequest();
                req.setProjectName(p.name());
                req.setRole(p.role());
                req.setProjectUrl(p.projectUrl());
                req.setDescription(p.description());
                req.setStartDate(p.startDate());
                req.setEndDate(p.endDate());
                run("project " + p.name(), () -> projectService.create(userId, req));
            }
        }

        if (candidateSkillService.getAllByCandidate(userId).isEmpty()) {
            List<Skill> catalog = skillDbMapper.selectList(new LambdaQueryWrapper<Skill>().eq(Skill::getIsActive, true));
            for (Skill skill : matchSkills(parsed.skillsText(), catalog)) {
                CandidateSkillCreateRequest req = new CandidateSkillCreateRequest();
                req.setSkillId(skill.getId());
                run("skill " + skill.getName(), () -> candidateSkillService.create(userId, req));
            }
        }
    }

    /** Catalog names look like "PostgreSQL / MySQL" or "CRM (Salesforce / HubSpot)": any alias in the text matches. */
    static List<Skill> matchSkills(String text, List<Skill> catalog) {
        List<Skill> matched = new ArrayList<>();
        if (isBlank(text)) {
            return matched;
        }
        for (Skill skill : catalog) {
            String main = skill.getName().replaceAll("\\(.*?\\)", "");
            for (String alias : main.split("/")) {
                String a = alias.trim();
                if (a.length() < 2) {
                    continue;
                }
                // short aliases (AI, Go) only match with exact case to avoid hitting ordinary words
                int flags = a.length() <= 3 ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
                Pattern p = Pattern.compile("(?<![\\p{L}\\p{N}+#.])" + Pattern.quote(a) + "(?![\\p{L}\\p{N}+#])", flags);
                if (p.matcher(text).find()) {
                    matched.add(skill);
                    break;
                }
            }
        }
        return matched;
    }

    private static void run(String what, Runnable action) {
        try {
            action.run();
        } catch (Exception ex) {
            log.warn("Skipped importing {} from CV: {}", what, ex.toString(), ex);
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
