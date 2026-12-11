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
    ApplicationResponse applyJob(Long studentId, ApplyRequest request);
    List<ApplicationResponse> getMyApplications(Long studentId);
    ApplicationResponse getApplicationDetailForEmployer(Long employerId, Long applicationId);
    Page<ApplicationResponse> getApplicationsByPostId(Long employerId, Long jobPostId, int page, int size);
    void updateApplicationStatus(Long employerId, Long applicationId, ApplicationStatus status, String note);
    boolean isCvInUse(Long studentId, Long cvId);
    EmployerDashboardStatsDto getStatsForEmployer(Long employerId, List<Long> postIds);
}