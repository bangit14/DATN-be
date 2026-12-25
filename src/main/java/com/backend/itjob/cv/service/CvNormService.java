package com.backend.itjob.cv.service;

import com.backend.itjob.cv.entity.CvNorm;

public interface CvNormService {
    /** Creates or replaces the CV's cv_norms row and marks the CV SUCCESS. */
    void save(Long cvId, CvNorm norm);
}
