package com.backend.itjob.profile.service;

import com.backend.itjob.profile.dto.request.EmployerRequest;
import com.backend.itjob.profile.dto.request.EmployerUpdateRequest;
import com.backend.itjob.profile.dto.response.EmployerResponse;

import java.util.List;
import java.util.UUID;

import com.backend.itjob.common.core.base.IBaseService;
import com.backend.itjob.profile.entity.Employer;

public interface EmployerService extends IBaseService<Employer> {

    EmployerResponse getByUserId(UUID userId);

    EmployerResponse updateMyProfile(UUID userId, EmployerUpdateRequest request);

    List<EmployerResponse> getAllByCompany(UUID callerUserId, UUID companyId);

    // VIEWER/PUBLIC (mọi user đã đăng nhập)
    EmployerResponse getPublicProfile(UUID viewerUserId, UUID targetUserId);

    String getFullNameByUserId(UUID userId);

    UUID getMyCompanyId(UUID userId);

    void autoCreateProfile(com.backend.itjob.profile.dto.request.AutoCreateProfileRequest request);
    void autoCreateProfile(UUID userId, String fullName);
}
