package com.backend.itjob.application.service;

import com.backend.itjob.application.dto.request.ApplyRequest;
import com.backend.itjob.application.dto.response.ApplicationResponse;
import com.backend.itjob.application.dto.response.EmployerDashboardStatsDto;
import com.backend.itjob.application.enums.ApplicationStatus;
import org.springframework.data.domain.Page;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.application.entity.Application;

public interface ApplicationService extends IService<Application> {
    ApplicationResponse applyJob(Long candidateUserId, ApplyRequest request);
    List<ApplicationResponse> getMyApplications(Long candidateUserId);
    ApplicationResponse getApplicationDetailForEmployer(Long employerId, Long applicationId);
    Page<ApplicationResponse> getApplicationsByPostId(Long employerId, Long jobPostId, int page, int size);
    Page<ApplicationResponse> getEmployerApplications(Long employerId, ApplicationStatus status, int page, int size);
    void updateApplicationStatus(Long employerId, Long applicationId, ApplicationStatus status, String note);
    boolean isCvInUse(Long candidateUserId, Long cvId);
    EmployerDashboardStatsDto getStatsForEmployer(Long employerId, List<Long> postIds);
}