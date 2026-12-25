package com.backend.itjob.cv.service;

import com.backend.itjob.cv.dto.CvUploadedEvent;
import com.backend.itjob.cv.entity.CV;
import com.backend.itjob.cv.entity.CvNorm;
import com.backend.itjob.cv.mapper.db.CVDbMapper;
import com.backend.itjob.cv.util.CvNormExtractor;
import com.backend.itjob.cv.util.CvProfileParser;
import com.backend.itjob.job.entity.Skill;
import com.backend.itjob.job.mapper.db.SkillDbMapper;
import com.backend.itjob.profile.mapper.db.CandidateSkillDbMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Builds cv_norms from the CV content after the save commits, so a slow or failing extraction never blocks the request. */
@Slf4j
@Component
@RequiredArgsConstructor
public class CvNormProcessor {

    private final CvNormService cvNormService;
    private final CVDbMapper cvDbMapper;
    private final SkillDbMapper skillDbMapper;
    private final CandidateSkillDbMapper candidateSkillDbMapper;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCvUploaded(CvUploadedEvent event) {
        process(event.cvId(), event.rawText());
    }

    /** CVs that have no cv_norms row yet (saved while the old NLP service was down). Does nothing once all have one. */
    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void backfill() {
        List<CV> missing = cvDbMapper.selectList(new LambdaQueryWrapper<CV>()
                .isNull(CV::getDeletedAt)
                .notInSql(CV::getId, "select cv_id from cv_norms"));
        for (CV cv : missing) {
            String content = StringUtils.firstNonBlank(cv.getRawText(), cv.getContentJson());
            if (content != null) {
                process(cv.getId(), content);
            }
        }
    }

    private void process(Long cvId, String content) {
        try {
            CvNorm norm = CvNormExtractor.extract(content);
            norm.setSkillsNorm(skills(cvId, content));
            cvNormService.save(cvId, norm); // marks the CV SUCCESS
        } catch (Exception ex) {
            log.error("Building cv_norms failed for CV {}: {}", cvId, ex.getMessage(), ex);
            cvDbMapper.update(null, new LambdaUpdateWrapper<CV>()
                    .set(CV::getNlpStatus, "FAILED")
                    .eq(CV::getId, cvId));
        }
    }

    /** Catalog skills the CV mentions, plus the ones the candidate declared on the profile. */
    private List<String> skills(Long cvId, String content) {
        Set<String> matched = new LinkedHashSet<>();
        for (Skill sk : skillDbMapper.selectList(new LambdaQueryWrapper<Skill>().eq(Skill::getIsActive, true))) {
            if (CvProfileParser.mentionsSkill(content, sk.getName())) {
                matched.add(sk.getName().strip().toLowerCase(Locale.ROOT));
            }
        }
        CV cv = cvDbMapper.selectById(cvId);
        if (cv != null && cv.getCandidateUserId() != null) {
            // Not CandidateSkillService: it requires a logged-in user, and this @Async thread has none.
            for (String name : candidateSkillDbMapper.selectSkillNamesByUserId(cv.getCandidateUserId())) {
                if (StringUtils.isNotBlank(name)) {
                    matched.add(name.strip().toLowerCase(Locale.ROOT));
                }
            }
        }
        return List.copyOf(matched);
    }
}
