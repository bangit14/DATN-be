package com.backend.itjob.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.auth.dto.admin.AdminUserDetail;
import com.backend.itjob.auth.dto.admin.AdminUserSummary;
import com.backend.itjob.auth.dto.admin.PageResponse;
import com.backend.itjob.auth.dto.admin.UpdateUserRoleRequest;
import com.backend.itjob.auth.dto.admin.UpdateUserStatusRequest;
import com.backend.itjob.auth.dto.admin.CreateEmployerRequest;
import com.backend.itjob.auth.entity.UserAccount;

import java.util.UUID;

public interface AdminService extends IService<UserAccount> {
    PageResponse<AdminUserSummary> listUsers(String q, String role, String status, int page, int size);
    AdminUserDetail getUserDetail(UUID userId);
    AdminUserDetail updateUserStatus(UUID userId, UpdateUserStatusRequest req);
    AdminUserDetail updateUserRole(UUID userId, UpdateUserRoleRequest req);
    AdminUserDetail createEmployer(CreateEmployerRequest req);
    com.backend.itjob.auth.dto.admin.AdminDashboardStats getDashboardStats();
}
