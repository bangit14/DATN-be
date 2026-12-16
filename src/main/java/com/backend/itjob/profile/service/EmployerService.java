package com.backend.itjob.profile.service;

import com.backend.itjob.profile.dto.request.EmployerRequest;
import com.backend.itjob.profile.dto.request.EmployerUpdateRequest;
import com.backend.itjob.profile.dto.response.EmployerResponse;

import com.backend.itjob.common.core.base.IBaseService;
import com.backend.itjob.profile.entity.Employer;

public interface EmployerService extends IBaseService<Employer> {

    EmployerResponse getByUserId(Long userId);

    EmployerResponse updateMyProfile(Long userId, EmployerUpdateRequest request);

    // VIEWER/PUBLIC (mọi user đã đăng nhập)
    EmployerResponse getPublicProfile(Long viewerUserId, Long targetUserId);

    String getFullNameByUserId(Long userId);

    Long getMyCompanyId(Long userId);

    void autoCreateProfile(com.backend.itjob.profile.dto.request.AutoCreateProfileRequest request);
    void autoCreateProfile(Long userId, String fullName);
}
