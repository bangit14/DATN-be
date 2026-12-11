package com.backend.itjob.profile.service;

import com.backend.itjob.profile.dto.request.CompanyRequest;
import com.backend.itjob.profile.dto.request.CompanyUpdateRequest;
import com.backend.itjob.profile.dto.response.CompanyBasicResponse;
import com.backend.itjob.profile.dto.response.CompanyResponse;

import java.util.List;

import com.backend.itjob.common.core.base.IBaseService;
import com.backend.itjob.profile.entity.Company;

public interface CompanyService extends IBaseService<Company> {

    CompanyResponse updateByUser(Long userId, CompanyUpdateRequest request);

    CompanyResponse getByUserId(Long userId);

    CompanyResponse getById(Long companyId);

    List<CompanyResponse> getAll();

    List<CompanyBasicResponse> getBasicBatch(List<Long> ids);
}
