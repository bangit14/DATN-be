package com.backend.itjob.cv.service;

import com.backend.itjob.common.client.AiNlpClient;
import com.backend.itjob.cv.dto.CvNlpRequest;
import com.backend.itjob.cv.dto.CvNlpResultDto;
import com.backend.itjob.cv.dto.CvUploadedEvent;
import com.backend.itjob.cv.entity.CV;
import com.backend.itjob.cv.mapper.db.CVDbMapper;
import com.backend.itjob.job.entity.Skill;
import com.backend.itjob.job.mapper.db.SkillDbMapper;
import com.backend.itjob.profile.dto.response.candidate.skill.CandidateSkillResponse;
import com.backend.itjob.profile.service.CandidateSkillService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Runs CV NLP after the upload transaction commits, so a slow or failing NLP service never blocks the request. */
@Slf4j
@Component
@RequiredArgsConstructor
public class CvNlpProcessor {

    private final AiNlpClient aiNlpClient;
    private final CvNormService cvNormService;
    private final CVDbMapper cvDbMapper;
    private final SkillDbMapper skillDbMapper;
    private final CandidateSkillService candidateSkillService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCvUploaded(CvUploadedEvent event) {
        try {
            CvNlpRequest request = new CvNlpRequest();
            request.setCvId(event.cvId());
            request.setRawText(event.rawText());
            // upsertFromNlpResult marks the CV SUCCESS
            cvNormService.upsertFromNlpResult(event.cvId(), aiNlpClient.processCv(request));
        } catch (Exception ex) {
            log.warn("NLP service unavailable for CV {}, applying catalog skill fallback: {}", event.cvId(), ex.getMessage());
            try {
                CvNlpResultDto fallback = buildFallbackCvNorm(event.cvId(), event.rawText());
                cvNormService.upsertFromNlpResult(event.cvId(), fallback);
            } catch (Exception inner) {
                log.error("Fallback CV norm failed for CV {}: {}", event.cvId(), inner.getMessage());
                cvDbMapper.update(null, new LambdaUpdateWrapper<CV>()
                        .set(CV::getNlpStatus, "FAILED")
                        .eq(CV::getId, event.cvId()));
            }
        }
    }

    private CvNlpResultDto buildFallbackCvNorm(Long cvId, String rawText) {
        Set<String> matched = new LinkedHashSet<>();
        String hay = StringUtils.defaultString(rawText).toLowerCase(Locale.ROOT);
        List<Skill> catalog = skillDbMapper.selectList(new LambdaQueryWrapper<Skill>().eq(Skill::getIsActive, true));
        if (catalog != null && !hay.isBlank()) {
            for (Skill sk : catalog) {
                if (StringUtils.isNotBlank(sk.getName())) {
                    String needle = sk.getName().strip().toLowerCase(Locale.ROOT);
                    if (!needle.isEmpty() && hay.contains(needle)) {
                        matched.add(needle);
                    }
                }
            }
        }
        CV cv = cvDbMapper.selectById(cvId);
        if (cv != null && cv.getCandidateUserId() != null) {
            List<CandidateSkillResponse> cSkills = candidateSkillService.getAllByCandidate(cv.getCandidateUserId());
            if (cSkills != null) {
                for (CandidateSkillResponse cs : cSkills) {
                    if (StringUtils.isNotBlank(cs.getSkillName())) {
                        matched.add(cs.getSkillName().strip().toLowerCase(Locale.ROOT));
                    }
                }
            }
        }
        CvNlpResultDto dto = new CvNlpResultDto();
        dto.setCvId(cvId);
        dto.setSkills(List.copyOf(matched));
        dto.setModelVersion("catalog-fallback");
        return dto;
    }
}
