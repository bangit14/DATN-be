package com.backend.itjob.cv.service;

import com.backend.itjob.common.client.AiNlpClient;
import com.backend.itjob.cv.dto.CvNlpRequest;
import com.backend.itjob.cv.dto.CvUploadedEvent;
import com.backend.itjob.cv.entity.CV;
import com.backend.itjob.cv.mapper.db.CVDbMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Runs CV NLP after the upload transaction commits, so a slow or failing NLP service never blocks the request. */
@Slf4j
@Component
@RequiredArgsConstructor
public class CvNlpProcessor {

    private final AiNlpClient aiNlpClient;
    private final CvNormService cvNormService;
    private final CVDbMapper cvDbMapper;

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
            log.error("NLP failed for CV {}: {}", event.cvId(), ex.getMessage());
            cvDbMapper.update(null, new LambdaUpdateWrapper<CV>()
                    .set(CV::getNlpStatus, "FAILED")
                    .eq(CV::getId, event.cvId()));
        }
    }
}
