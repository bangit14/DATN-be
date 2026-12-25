package com.backend.itjob.cv.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.itjob.cv.entity.CV;
import com.backend.itjob.cv.entity.CvNorm;
import com.backend.itjob.cv.mapper.db.CVDbMapper;
import com.backend.itjob.cv.mapper.db.CvNormDbMapper;
import com.backend.itjob.cv.service.CvNormService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class CvNormServiceImpl implements CvNormService {
    private final CVDbMapper cvDbMapper;
    private final CvNormDbMapper cvNormDbMapper;

    @Override
    @Transactional
    public void save(Long cvId, CvNorm norm) {
        CV cv = cvDbMapper.selectById(cvId);
        if (cv == null) {
            throw new IllegalArgumentException("CV not found: " + cvId);
        }

        CvNorm existing = cvNormDbMapper.selectOne(
                new LambdaQueryWrapper<CvNorm>().eq(CvNorm::getCvId, cvId)
        );
        norm.setCvId(cvId);
        norm.setModelVersion("java-rules");
        norm.setProcessedAt(OffsetDateTime.now());
        if (existing == null) {
            cvNormDbMapper.insert(norm);
        } else {
            norm.setId(existing.getId());
            cvNormDbMapper.updateById(norm);
        }

        cv.setNlpStatus("SUCCESS");
        cv.setProcessedAt(OffsetDateTime.now());
        cvDbMapper.updateById(cv);
    }
}
